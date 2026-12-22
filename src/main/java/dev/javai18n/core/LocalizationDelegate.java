/*
 * Copyright 2026 Clyde Gerber
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.javai18n.core;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import dev.javai18n.core.Localizable.LocaleEvent;
import dev.javai18n.core.Localizable.LocaleEventListener;
import static dev.javai18n.core.LocalizableLogger.I18N_LOGGER;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Implements the methods of {@link Localizable} for an object that embeds it, with resource bundles that follow
 * the object's class hierarchy. A class that implements {@code Localizable} can construct a
 * {@code LocalizationDelegate}, passing itself, and forward the interface's methods to it;
 * {@link LocalizableImpl} does this for you. A class that implements {@code Localizable} without a delegate can
 * return any {@code ResourceBundle} it likes, and gets no inheritance.
 *
 * <h2>Bundle names</h2>
 * <p>Each class's bundle is named by appending a suffix to the class's fully qualified name. The suffix is
 * {@code Bundle} unless the application chooses another (see {@link AssociativeResourceBundleControlProvider} for
 * the class path and {@link AssociativeResourceBundleProvider#AssociativeResourceBundleProvider(String)} for the
 * module path), so the bundle for {@code com.example.Invoice} is {@code com/example/InvoiceBundle}, in any of the
 * formats {@link AssociativeResourceBundleLocator} supports.</p>
 *
 * <h2>Lookup order</h2>
 * <p>{@link #getResourceBundle()} returns a {@link NestedResourceBundle} chain with one level for each class from
 * the object's concrete class up through its {@code Localizable} superclasses. A class with no bundle is skipped,
 * so a subclass's bundle needs only the keys it adds or changes. A key is resolved in the most specific class
 * whose bundle defines it. Within each level, the bundle is loaded as {@link ResourceBundle#getBundle(String,
 * Locale)} loads it:</p>
 * <ol>
 *   <li>the bundles for the object's locale and its parent locales, for example {@code InvoiceBundle_fr_CA} and
 *       {@code InvoiceBundle_fr} for {@code Locale.CANADA_FRENCH};</li>
 *   <li>if none of those exists, the bundles for the JVM's default locale, {@link Locale#getDefault()}, and its
 *       parent locales;</li>
 *   <li>the base bundle, for example {@code InvoiceBundle}.</li>
 * </ol>
 * <p>Only then does the lookup move up to the superclass's level. Because step 2 depends on the machine the JVM
 * runs on, an application that wants the base bundles to be the final fallback everywhere can call
 * {@code Locale.setDefault(Locale.ROOT)} at startup.</p>
 *
 * <h2>Callback registration</h2>
 * <p>Bundles are loaded through the {@link GetResourceBundleCallback} registered with
 * {@link GetResourceBundleRegistrar} for the module of each class in the hierarchy. On the module path, each
 * module that contains {@code Localizable} classes must register a singleton callback before their bundles are
 * first loaded, typically in a static block:</p>
 * <pre>{@code
 * static
 * {
 *     GetResourceBundleRegistrar.registerGetResourceBundleCallback(callback);
 * }
 * }</pre>
 * <p>A subclass in another module needs that module's callback as well. On the class path, every class is in the
 * unnamed module, which this library registers itself, so applications need not register a callback.</p>
 *
 * <p>The delegate is thread-safe. The initial locale is {@link Locale#getDefault()} at construction.</p>
 */
public class LocalizationDelegate
{
    /**
     * The class for which this delegate handles Localizable functionality. ResourceBundles will be searched using
     * the name of the class plus the suffix "Bundle" and a NestedResourceBundle will be used to support polymorphic
     * localization.
     */
    protected Localizable localizedObject;

    /**
     * The locale for the Localizable object.
     */
    protected Locale locale = Locale.getDefault();

    /**
     * The ResourceBundle for this object's current locale.
     */
    protected ResourceBundle rb;

    /**
     * Get the current Locale for ResourceBundles provided by the object.
     *
     * @return The Locale for ResourceBundles provided by the object.
     */
    public Locale getBundleLocale()
    {
        rwLock.readLock().lock();
        try { return locale; }
        finally { rwLock.readLock().unlock(); }
    }

    /**
     * Set the current Locale for ResourceBundles provided by the object.
     *
     * @param locale The intended Locale for ResourceBundles provided by the object.
     * @throws dev.javai18n.core.NoCallbackRegisteredForModuleException if a callback has not been registered for the
     *         module.
     */
    public void setBundleLocale(Locale locale)
    {
        LocaleEventListener[] snapshot;
        rwLock.writeLock().lock();
        try
        {
            this.locale = locale;
            rb = getNestedResourceBundle();
            snapshot = listeners.toArray(LocaleEventListener[]::new);
        }
        finally { rwLock.writeLock().unlock(); }
        LocaleEvent event = new LocaleEvent(localizedObject);
        for (LocaleEventListener listener : snapshot)
        {
            listener.processLocaleEvent(event);
        }
    }

    /**
     * Returns the Locales supported by the object.
     *
     * @return The Locales supported by the object.
     */
    public Locale[] getAvailableLocales()
    {
        return Locale.getAvailableLocales();
    }

    /**
     * Returns the ResourceBundle for the object according to its locale.
     *
     * @return The ResourceBundle for the object according to its locale.
     * @throws dev.javai18n.core.NoCallbackRegisteredForModuleException if a callback has not been registered for the
     *         module.
     */
    public ResourceBundle getResourceBundle()
    {
        rwLock.readLock().lock();
        try
        {
            if (null != rb) return rb;
        }
        finally { rwLock.readLock().unlock(); }
        rwLock.writeLock().lock();
        try
        {
            if (null == rb) rb = getNestedResourceBundle();
            return rb;
        }
        finally { rwLock.writeLock().unlock(); }
    }

    /**
     * Get a NestedResourceBundle for the localizedObject and its current locale. Subclasses in different modules
     * must ensure that a GetResourceBundleCallback from their module is registered with the GetResourceBundleRegistrar.
     * @return A NestedResourceBundle associated with this object's class and locale.
     * @throws dev.javai18n.core.NoCallbackRegisteredForModuleException if no callback has been registered for the module.
     */
    protected NestedResourceBundle getNestedResourceBundle()
    {
        NestedResourceBundle bundle = null;
        Class<?> clazz = null;
        for (Class<?> c : classHierarchy)
        {
            ResourceBundle delegate = null;
            clazz = c;
            Module module = clazz.getModule();
            GetResourceBundleCallback caller = GetResourceBundleRegistrar.getCallbackForModule(module);
            if (null == caller)
            {
                NoCallbackRegisteredForModuleException ex = new NoCallbackRegisteredForModuleException(module.getName());
                if (null != I18N_LOGGER) // Defer logging until initialization is complete
                {
                    I18N_LOGGER.log(System.Logger.Level.ERROR, "no.callback.for.module", module.getName(), ex);
                }
                throw ex;
            }
            try
            {
                // One might expect the following to work and eliminate the need for the callback:
                // delegate = ResourceBundle.getBundle(clazz.getName(), getLocale(), module);
                // That was not my experience, despite trying various combinations of "uses" and "opens" statements
                // in module-info.java files and --add-opens and --add-reads options to the command line.
                delegate = caller.getResourceBundle(clazz.getName(), getBundleLocale());
            }
            catch (MissingResourceException e)
            {
                if (null != I18N_LOGGER) // Defer logging until initialization is complete
                {
                    I18N_LOGGER.log(System.Logger.Level.DEBUG, "missing.resource.loading.nested.bundle", clazz.getName(),
                        getBundleLocale().getDisplayName(), e);
                }
            }
            if (null != delegate)
            {
                bundle = new NestedResourceBundle(delegate, bundle, clazz.getName());
            }
        }
        if (null == bundle) throw new MissingResourceException("Unable to locate ResourceBundle for " + clazz.getName(),
                clazz.getName(), null);
        return bundle;
    }

    /**
     * Updates the ResourceBundle for the object based on its current locale.
     * @throws dev.javai18n.core.NoCallbackRegisteredForModuleException if a callback has not been registered for the
     *         module.
     */
    public void updateResourceBundle()
    {
        rwLock.writeLock().lock();
        try
        {
            rb = getNestedResourceBundle();
        }
        finally { rwLock.writeLock().unlock(); }
    }

    /**
     * Lock guarding {@code locale}, {@code rb}, and {@code listeners}.
     */
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();

    /**
     * The set of LocaleEventListeners.
     */
    protected final Set<LocaleEventListener> listeners = Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * Register LocaleEventListeners.
     *
     * @param listener A LocaleEventListener that is to be notified when
     *        the Localizable object updates its Locale.
     */
    public void addLocaleEventListener(LocaleEventListener listener)
    {
        rwLock.writeLock().lock();
        try
        {
            listeners.add(listener);
        }
        finally { rwLock.writeLock().unlock(); }
    }

    /**
     * Unregister LocaleEventListeners.
     *
     * @param listener A LocaleEventListener that is no longer to be notified
     *                 when the Localizable object updates its Locale.
     */
    public void removeLocaleEventListener(LocaleEventListener listener)
    {
        rwLock.writeLock().lock();
        try
        {
            listeners.remove(listener);
        }
        finally { rwLock.writeLock().unlock(); }
    }

    /**
     * The class hierarchy from the concrete class up to (but not including) the i18n module classes.
     */
    private final List<Class<?>> classHierarchy;

    /**
     * Construct a LocalizationDelegate.
     * @param localizedObject A Localizable for which this delegate handles Localizable functionality.
     */
    public LocalizationDelegate(Localizable localizedObject)
    {
        this.localizedObject = localizedObject;
        this.classHierarchy = computeClassHierarchy();
    }

    private List<Class<?>> computeClassHierarchy()
    {
        ArrayList<Class<?>> hierarchy = new ArrayList<>();
        Class<?> clazz = localizedObject.getClass();
        Module i18nModule = Localizable.class.getModule();
        while (Localizable.class.isAssignableFrom(clazz))
        {
            hierarchy.add(clazz);
            clazz = clazz.getSuperclass();
            Module clazzModule = clazz.getModule();
            if (clazzModule.isNamed() && clazzModule.equals(i18nModule)) break;
        }
        // Reverse so base class is processed first
        Collections.reverse(hierarchy);
        return Collections.unmodifiableList(hierarchy);
    }
}
