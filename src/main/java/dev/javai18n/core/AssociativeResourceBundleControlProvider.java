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

import java.util.ResourceBundle;
import java.util.spi.ResourceBundleControlProvider;

/**
 * A ResourceBundleControlProvider that uses an AssociativeResourceBundleControl to locate ResourceBundles.
 * The JDK consults it for ResourceBundle lookups made from the class path.
 * <p>
 * The suffix appended to a baseName defaults to "Bundle". An application on the class path can choose a
 * different one by setting the system property named by {@link #SUFFIX_PROPERTY}, for example
 * {@code -Ddev.javai18n.core.bundleSuffix=Strings}. The property is read once, when this class is
 * initialized, so it must be set before the first ResourceBundle is loaded. Bundles that use the default
 * suffix are still found, after any that use the configured one.
 */
public class AssociativeResourceBundleControlProvider implements ResourceBundleControlProvider
{
    /**
     * The name of the system property that selects the suffix used on the class path:
     * {@value}.
     */
    public static final String SUFFIX_PROPERTY = "dev.javai18n.core.bundleSuffix";

    /**
     * Constructs an AssociativeResourceBundleControlProvider.
     */
    public AssociativeResourceBundleControlProvider() {}

    /**
     * A static AssociativeResourceBundleControl exposed to the package.
     */
    protected static final AssociativeResourceBundleControl CONTROL =
            new AssociativeResourceBundleControl(System.getProperty(SUFFIX_PROPERTY, "Bundle"));

    /**
     * Return the control that locates ResourceBundles by adding the configured suffix (by default "Bundle")
     * to the baseName and searching for matching java classes, JSON files, XML files and properties files.
     *
     * @param baseName
     *        The baseName of the desired resource bundle.
     * @return The AssociativeResourceBundleControl.
     * @throws NullPointerException
     *         If baseName is null.
     */
    @Override
    public ResourceBundle.Control getControl(String baseName)
    {
        return CONTROL;
    }
}
