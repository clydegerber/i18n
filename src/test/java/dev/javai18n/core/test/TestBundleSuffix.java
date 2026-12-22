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
import java.util.ResourceBundle;
import dev.javai18n.core.AssociativeResourceBundleControl;
import dev.javai18n.core.AssociativeResourceBundleProvider;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for constructing AssociativeResourceBundleControl and AssociativeResourceBundleProvider with a
 * bundle-name suffix other than the default, "Bundle".
 */
public class TestBundleSuffix
{
    private static final String CUSTOM_SUFFIX_BASE_NAME = "dev.javai18n.core.test.CustomSuffix";

    /**
     * Tests that a null suffix is rejected by both constructors.
     */
    @Test
    public void testNullSuffix()
    {
        Exception e = assertThrows(NullPointerException.class,
                () -> { new AssociativeResourceBundleControl(null); },
                "Exception not thrown");
        assertEquals("suffix is null", e.getMessage());
        e = assertThrows(NullPointerException.class,
                () -> { new AssociativeResourceBundleProvider(null); },
                "Exception not thrown");
        assertEquals("suffix is null", e.getMessage());
    }

    /**
     * Tests that a control constructed with a custom suffix finds bundles named with that suffix.
     */
    @Test
    public void testControlCustomSuffix()
    {
        AssociativeResourceBundleControl control = new AssociativeResourceBundleControl("Strings");
        ClassLoader loader = this.getClass().getClassLoader();

        ResourceBundle root = assertDoesNotThrow(() ->
            control.newBundle(CUSTOM_SUFFIX_BASE_NAME, Locale.ROOT, "json", loader, false));
        assertNotNull(root);
        assertEquals("Value for key1 from CustomSuffixStrings.json for root locale.", root.getString("key1"));

        ResourceBundle french = assertDoesNotThrow(() ->
            control.newBundle(CUSTOM_SUFFIX_BASE_NAME, Locale.FRENCH, "java.properties", loader, false));
        assertNotNull(french);
        assertEquals("Value for key1 from CustomSuffixStrings_fr.properties.", french.getString("key1"));
    }

    /**
     * Tests that a control with a custom suffix still falls back to a bundle named by the baseName alone.
     */
    @Test
    public void testControlCustomSuffixFallsBackToBaseName()
    {
        AssociativeResourceBundleControl control = new AssociativeResourceBundleControl("Strings");
        ResourceBundle rb = assertDoesNotThrow(() ->
            control.newBundle("dev.javai18n.core.test.PropertiesFileNoSuffix", Locale.ROOT, "java.properties",
                this.getClass().getClassLoader(), false));
        assertNotNull(rb);
        assertEquals("Value for key1 from PropertiesFileNoSuffix.properties", rb.getString("key1"));
    }

    /**
     * Tests that a control with a custom suffix falls back to bundles that use the default suffix, "Bundle".
     */
    @Test
    public void testControlCustomSuffixFallsBackToDefaultSuffix()
    {
        AssociativeResourceBundleControl control = new AssociativeResourceBundleControl("Strings");
        ResourceBundle rb = assertDoesNotThrow(() ->
            control.newBundle("dev.javai18n.core.test.LocalizableSub3", Locale.ROOT, "java.properties",
                this.getClass().getClassLoader(), false));
        assertNotNull(rb);
        assertEquals("Value for key2 from LocalizableSub3Bundle.properties for root locale.", rb.getString("key2"));
    }

    /**
     * Tests that a control with a custom suffix prefers a bundle with that suffix over one with the default
     * suffix in the same format.
     */
    @Test
    public void testControlCustomSuffixTakesPrecedence()
    {
        ClassLoader loader = this.getClass().getClassLoader();
        String baseName = "dev.javai18n.core.test.BothSuffixes";

        ResourceBundle custom = assertDoesNotThrow(() ->
            new AssociativeResourceBundleControl("Strings").newBundle(baseName, Locale.ROOT, "java.properties",
                loader, false));
        assertEquals("Value for key1 from BothSuffixesStrings.properties.", custom.getString("key1"));

        ResourceBundle standard = assertDoesNotThrow(() ->
            new AssociativeResourceBundleControl().newBundle(baseName, Locale.ROOT, "java.properties", loader,
                false));
        assertEquals("Value for key1 from BothSuffixesBundle.properties.", standard.getString("key1"));
    }

    /**
     * Tests that a control constructed without a suffix uses "Bundle" and so does not find custom-suffix bundles.
     */
    @Test
    public void testControlDefaultSuffix()
    {
        AssociativeResourceBundleControl control = new AssociativeResourceBundleControl();
        ClassLoader loader = this.getClass().getClassLoader();

        ResourceBundle rb = assertDoesNotThrow(() ->
            control.newBundle("dev.javai18n.core.test.LocalizableSub3", Locale.ROOT, "java.properties", loader,
                false));
        assertNotNull(rb);
        assertEquals("Value for key2 from LocalizableSub3Bundle.properties for root locale.", rb.getString("key2"));

        assertNull(assertDoesNotThrow(() ->
            control.newBundle(CUSTOM_SUFFIX_BASE_NAME, Locale.ROOT, "json", loader, false)));
    }

    /**
     * Tests that a provider constructed with a custom suffix finds bundles named with that suffix.
     */
    @Test
    public void testProviderCustomSuffix()
    {
        AssociativeResourceBundleProvider provider = new AssociativeResourceBundleProvider("Strings");

        ResourceBundle root = provider.getBundle(CUSTOM_SUFFIX_BASE_NAME, Locale.ROOT);
        assertNotNull(root);
        assertEquals("Value for key1 from CustomSuffixStrings.json for root locale.", root.getString("key1"));

        ResourceBundle french = provider.getBundle(CUSTOM_SUFFIX_BASE_NAME, Locale.FRENCH);
        assertNotNull(french);
        assertEquals("Value for key1 from CustomSuffixStrings_fr.properties.", french.getString("key1"));
    }

    /**
     * Tests that a provider constructed without a suffix uses "Bundle" and so does not find custom-suffix bundles.
     */
    @Test
    public void testProviderDefaultSuffix()
    {
        AssociativeResourceBundleProvider provider = new AssociativeResourceBundleProvider();

        ResourceBundle rb = provider.getBundle("dev.javai18n.core.test.LocalizableSub3", Locale.ROOT);
        assertNotNull(rb);
        assertEquals("Value for key2 from LocalizableSub3Bundle.properties for root locale.", rb.getString("key2"));

        assertNull(provider.getBundle(CUSTOM_SUFFIX_BASE_NAME, Locale.ROOT));
    }
}
