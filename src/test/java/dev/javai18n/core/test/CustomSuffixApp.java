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
package dev.javai18n.core.test;

import java.util.Locale;
import java.util.MissingResourceException;

/**
 * A program run in a separate JVM by TestClassPathSuffix, so that the class-path suffix system property is
 * set before the first ResourceBundle is loaded. It prints one line for a class whose bundle uses the suffix
 * "Strings" and one for a class whose bundle uses "Bundle".
 */
public final class CustomSuffixApp
{
    private CustomSuffixApp()
    {
    }

    /**
     * Print the value of key1 from CustomSuffix's bundle and of key2 from LocalizableSub3's bundle, or
     * "missing" for a key that cannot be found.
     *
     * @param args Ignored.
     */
    public static void main(String[] args)
    {
        System.out.println(lookup(new CustomSuffix(), "key1"));
        System.out.println(lookup(new LocalizableSub3(), "key2"));
    }

    private static String lookup(BaseLocalizable localizable, String key)
    {
        try
        {
            // Throws MissingResourceException if no class in the hierarchy has a bundle.
            localizable.setBundleLocale(Locale.ROOT);
            return localizable.getResourceBundle().getString(key);
        }
        catch (MissingResourceException e)
        {
            return "missing";
        }
    }
}
