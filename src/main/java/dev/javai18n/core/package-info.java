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

/**
 * Localization built on {@link java.util.ResourceBundle}, organized around two interfaces.
 *
 * <ul>
 *   <li>{@link dev.javai18n.core.Localizable} is implemented by objects that own a locale and a resource bundle
 *       and announce locale changes to their {@link dev.javai18n.core.Localizable.LocaleEventListener}s.</li>
 *   <li>A {@link dev.javai18n.core.Resource} names an entry in a {@code Localizable} object's bundle by pairing
 *       the object with a key.</li>
 *   <li>{@link dev.javai18n.core.Resourceful} is implemented by objects that take their content from a
 *       {@code Resource}, so they can reload whenever that object's locale changes.</li>
 * </ul>
 *
 * <h2>Bundle inheritance</h2>
 * <p>A {@code Localizable} class that delegates to {@link dev.javai18n.core.LocalizationDelegate}, or extends
 * {@link dev.javai18n.core.LocalizableImpl}, gets bundles that follow its class hierarchy: a subclass's bundle
 * holds only the keys it changes, and every other key comes from a superclass's bundle. The
 * {@code LocalizationDelegate} documentation gives the naming rule and the full lookup order, including the
 * fallback to the JVM's default locale.</p>
 *
 * <h2>Loading bundles</h2>
 * <p>Bundles can be Java classes, JSON, XML or properties files, tried in that order by
 * {@link dev.javai18n.core.AssociativeResourceBundleLocator}. JSON and XML bundles can hold typed objects that
 * implement {@link dev.javai18n.core.AttributeCollection}; see
 * {@link dev.javai18n.core.AttributeCollectionResourceBundle}. On the class path,
 * {@link dev.javai18n.core.AssociativeResourceBundleControl} is installed automatically through
 * {@link dev.javai18n.core.AssociativeResourceBundleControlProvider}. On the module path, each module declares
 * its bundles through a subclass of {@link dev.javai18n.core.AssociativeResourceBundleProvider} and registers a
 * {@link dev.javai18n.core.GetResourceBundleCallback} with {@link dev.javai18n.core.GetResourceBundleRegistrar}.
 * The same application code works in either mode.</p>
 *
 * <h2>Logging</h2>
 * <p>{@link dev.javai18n.core.LocalizableLogger} is a {@link java.lang.System.Logger} that is also
 * {@code Localizable}: its messages are bundle keys, so log output follows the logger's locale.</p>
 */
package dev.javai18n.core;
