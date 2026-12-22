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

import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.ResourceBundle;
import dev.javai18n.core.XMLResourceBundle;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for XMLResourceBundle.
 */
public class TestXmlResourceBundle
{
    @BeforeAll
    public static void registerTypes()
    {
        I18NTestModuleRegistrar.ensureRegistered();
    }

    @Test
    public void testValidInput()
    {
        Module module = this.getClass().getModule();
        InputStream stream = assertDoesNotThrow(() -> module.getResourceAsStream("dev/javai18n/core/test/LocalizableSub3Bundle_fr.xml"));
        XMLResourceBundle xmlBundle = assertDoesNotThrow(() -> new XMLResourceBundle(stream));
        assertEquals(xmlBundle.getString("key2"), "Value for key2 from LocalizableSub3Bundle_fr.xml.");
    }

    @Test
    public void testInvalidInput()
    {
        {
            InputStream inputStream = new ByteArrayInputStream(
                      ("<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "</properties>").getBytes());
            assertThrows(IOException.class, ()->{ new XMLResourceBundle(inputStream); },
                "Exception not thrown");
        }
        {
            InputStream inputStream = new ByteArrayInputStream(
                      ("<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>").getBytes());
            assertThrows(IOException.class, ()->{ new XMLResourceBundle(inputStream); },
                "Exception not thrown");
        }
        {
            InputStream inputStream = new ByteArrayInputStream(
                      ("<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>" +
                       "</properties>").getBytes());
            Exception e = assertThrows(IOException.class, ()->{ new XMLResourceBundle(inputStream); },
                "Exception not thrown");
            assertEquals("Failed to parse any properties from the specified stream",
                e.getMessage());
        }
        {
            InputStream inputStream = new ByteArrayInputStream(
                      ("<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>" +
                           "<array>" +
                           "</array>" +
                       "</properties>").getBytes());
            assertThrows(IOException.class, ()->{ new XMLResourceBundle(inputStream); },
                "Exception not thrown");
        }
        {
            InputStream inputStream = new ByteArrayInputStream(
                      ("<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>" +
                           "<properties>" +
                           "</properties>" +
                       "</properties>").getBytes());
            assertThrows(IOException.class, ()->{ new XMLResourceBundle(inputStream); },
                "Exception not thrown");
        }
        {
            InputStream inputStream = new ByteArrayInputStream(
                      ("<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>" +
                           "<entry key='key1'>" +
                               "<object>" +
                                   "<entry key='name'>My name</entry>" +
                                   "<entry key='value'>My value</entry>" +
                               "</object>" +
                           "</entry>" +
                       "</properties>").getBytes());
            assertThrows(IOException.class, ()->{ new XMLResourceBundle(inputStream); },
                "Exception not thrown");
        }
        {
            InputStream inputStream = new ByteArrayInputStream(
                      ("<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>" +
                           "<entry key='key1'>" +
                               "<object type='foo'>" +
                                   "<entry key='name'>My name</entry>" +
                                   "<entry key='value'>My value</entry>" +
                               "</object>" +
                           "</entry>" +
                       "</properties>").getBytes());
            Exception e = assertThrows(IOException.class, ()->{ new XMLResourceBundle(inputStream); },
                "Exception not thrown");
            assertEquals("Class foo is not in a registered AttributeCollection package",
                e.getMessage());
        }
    }

    @Test
    public void testNestedObject()
    {
        String input = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>" +
                           "<entry key='key1'>" +
                               "<object type='dev.javai18n.core.test.NestedAttributeCollection'>" +
                                   "<entry key='name'>My name</entry>" +
                                   "<entry key='value'>My value</entry>" +
                                   "<entry key='coll'>" +
                                       "<object type='dev.javai18n.core.test.SimpleAttributeCollection'>" +
                                           "<entry key='name'>foo</entry>" +
                                           "<entry key='value'>bar</entry>" +
                                       "</object>" +
                                   "</entry>" +
                               "</object>" +
                           "</entry>" +
                       "</properties>";
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        XMLResourceBundle xmlBundle = assertDoesNotThrow(()->new XMLResourceBundle(inputStream));
        SimpleAttributeCollection expected = new SimpleAttributeCollection("foo", "bar");
        NestedAttributeCollection nested = (NestedAttributeCollection) xmlBundle.getObject("key1");
        SimpleAttributeCollection actual = nested.coll;
        assertEquals(expected, actual);
    }

    @Test
    public void testNestedArray()
    {
        String input = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>" +
                           "<entry key='key1'>" +
                               "<array>" +
                                   "<array>" +
                                       "<item>abc</item>" +
                                       "<item>123</item>" +
                                   "</array>" +
                                   "<array>" +
                                       "<item>xyz</item>" +
                                       "<item>321</item>" +
                                   "</array>" +
                               "</array>" +
                           "</entry>" +
                       "</properties>";
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        XMLResourceBundle xmlBundle = assertDoesNotThrow(()->new XMLResourceBundle(inputStream));
        Object[] array = (Object[]) xmlBundle.getObject("key1");
        assertEquals(2, array.length);
        String[] sarray = (String[]) array[0];
        assertEquals(2, sarray.length);
        assertEquals("123", sarray[1]);
    }

   @Test
    public void testNumericValues()
    {
        String input = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>" +
                           "<entry key='key1'>" +
                               "<object type='dev.javai18n.core.test.NumericValueAttributeCollection'>" +
                                   "<entry key='intValue'>5</entry>" +
                                   "<entry key='doubleValue'>2.5</entry>" +
                               "</object>" +
                           "</entry>" +
                       "</properties>";
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        XMLResourceBundle xmlBundle = assertDoesNotThrow(()->new XMLResourceBundle(inputStream));
        NumericValueAttributeCollection coll = (NumericValueAttributeCollection) xmlBundle.getObject("key1");
        NumericValueAttributeCollection expected = new NumericValueAttributeCollection("", 5, 2.5, false);
        assertEquals(expected, coll);
    }

   @Test
    public void testBooleanValues()
    {
        String input = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>" +
                           "<entry key='key1'>" +
                               "<object type='dev.javai18n.core.test.NumericValueAttributeCollection'>" +
                                   "<entry key='booleanValue'>true</entry>" +
                               "</object>" +
                           "</entry>" +
                       "</properties>";
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        XMLResourceBundle xmlBundle = assertDoesNotThrow(()->new XMLResourceBundle(inputStream));
        NumericValueAttributeCollection coll = (NumericValueAttributeCollection) xmlBundle.getObject("key1");
        NumericValueAttributeCollection expected = new NumericValueAttributeCollection("", 0, 0, true);
        assertEquals(expected, coll);
    }

    /**
     * Test the behavior of an XML document with no string, object or array for an entry element
     * within an AttributeCollection object.
     */
   @Test
    public void testNullValues()
    {
        String input = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>" +
                           "<entry key='key1'>" +
                               "<object type='dev.javai18n.core.test.NumericValueAttributeCollection'>" +
                                   "<entry key='stringValue'/>" +
                               "</object>" +
                           "</entry>" +
                       "</properties>";
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        XMLResourceBundle xmlBundle = assertDoesNotThrow(()->new XMLResourceBundle(inputStream));
        NumericValueAttributeCollection coll = (NumericValueAttributeCollection) xmlBundle.getObject("key1");
        NumericValueAttributeCollection expected = new NumericValueAttributeCollection(null, 0, 0, false);
        assertEquals(expected, coll);
    }

    /**
     * Tests that a null top-level entry value throws an IOException.
     */
    @Test
    public void testTopLevelNullValueThrows()
    {
        String input = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>" +
                           "<entry key='key1'/>" +
                           "<entry key='key2'>value2</entry>" +
                       "</properties>";
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        Exception e = assertThrows(IOException.class, ()->{ new XMLResourceBundle(inputStream); },
            "Exception not thrown");
        assertEquals("XML format error - null value for key: key1", e.getMessage());
    }

    @Test
    public void testObjectWithArrayField()
    {
        String input = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>" +
                           "<entry key='My Object'>" +
                               "<object type='dev.javai18n.core.test.AttributeCollectionWithStringArray'>" +
                                   "<entry key='name'>My name</entry>" +
                                   "<entry key='value'>My value</entry>" +
                                   "<entry key='values'>" +
                                       "<array>" +
                                           "<item>foo</item>" +
                                           "<item>bar</item>" +
                                           "<item>baz</item>" +
                                       "</array>" +
                                   "</entry>" +
                               "</object>" +
                           "</entry>" +
                       "</properties>";
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        XMLResourceBundle xmlBundle = assertDoesNotThrow(()->new XMLResourceBundle(inputStream));
        AttributeCollectionWithStringArray coll = (AttributeCollectionWithStringArray) xmlBundle.getObject("My Object");
        String[] array = coll.getValues();
        assertEquals(3, array.length);
    }

    /**
     * Tests that an unrecognized DTD system ID is blocked by the EntityResolver.
     */
    @Test
    public void testUnrecognizedDtdSystemIdBlocked()
    {
        InputStream inputStream = new ByteArrayInputStream(
                  ("<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                   "<!DOCTYPE properties SYSTEM \"http://evil.com/malicious.dtd\">" +
                   "<properties>" +
                       "<entry key='key1'>value1</entry>" +
                   "</properties>").getBytes());
        Exception e = assertThrows(IOException.class, () -> { new XMLResourceBundle(inputStream); },
                "Exception not thrown");
        assertEquals("Resolution of external entity blocked: http://evil.com/malicious.dtd",
                e.getMessage());
    }

    @Test
    public void testSubstitutionVariable()
    {
        String input = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                       "<!DOCTYPE properties PUBLIC \"-//dev.javai18n//DTD Properties//EN\" \"dev/javai18n/core/properties.dtd\">" +
                       "<properties>" +
                           "<entry key='message'>Hello, {0}! You have {1} messages.</entry>" +
                       "</properties>";
        InputStream inputStream = new ByteArrayInputStream(input.getBytes());
        XMLResourceBundle xmlBundle = assertDoesNotThrow(() -> new XMLResourceBundle(inputStream));
        String pattern = xmlBundle.getString("message");
        String result = MessageFormat.format(pattern, "World", 3);
        assertEquals("Hello, World! You have 3 messages.", result);
    }

    @Test
    public void testEmptyXmlFileDoesNotHideNonEmptyPropertiesFile()
    {
        ResourceBundle rb = ResourceBundle.getBundle("dev.javai18n.core.test.EmptyXmlNonEmptyProperties");
        assertEquals("Value for key1 from EmptyXmlNonEmptyPropertiesBundle.properties", rb.getString("key1"));
    }

    @Test
    public void testFromGetBundle()
    {
        XMLResourceBundle xmlBundle = (XMLResourceBundle) ResourceBundle.getBundle("dev.javai18n.core.test.XmlProperties");
        assertEquals(xmlBundle.getString("key1"), "value1");
        assertEquals(xmlBundle.getString("key2"), "value2");
        String [] array = xmlBundle.getStringArray("key3");
        assertNotNull(array);
        assertEquals(3, array.length);
        assertEquals("value3A", array[0]);
        assertEquals("value3B", array[1]);
        assertEquals("value3C", array[2]);
        SimpleAttributeCollection coll = (SimpleAttributeCollection) xmlBundle.getObject("key4");
        SimpleAttributeCollection expectedColl = new SimpleAttributeCollection("My name", "My value");
        assertEquals(coll, expectedColl);
        assertEquals(xmlBundle.getString("key5"), "value5");
        Object [] objArray = (Object[]) xmlBundle.getObject("key6");
        assertEquals(3, objArray.length);
        SimpleAttributeCollection collA = new SimpleAttributeCollection("My nameA", "My valueA");
        SimpleAttributeCollection collB = new SimpleAttributeCollection("My nameB", "My valueB");
        SimpleAttributeCollection collC = new SimpleAttributeCollection("My nameC", "My valueC");
        SimpleAttributeCollection objA = (SimpleAttributeCollection) objArray[0];
        SimpleAttributeCollection objB = (SimpleAttributeCollection) objArray[1];
        SimpleAttributeCollection objC = (SimpleAttributeCollection) objArray[2];
        assertEquals(collA, objA);
        assertEquals(collB, objB);
        assertEquals(collC, objC);
    }

    /**
     * A ProxySelector that records every URI a connection asks it about and allows no connection.
     */
    private static final class RecordingProxySelector extends ProxySelector
    {
        private final List<URI> requested = Collections.synchronizedList(new ArrayList<>());

        @Override
        public List<Proxy> select(URI uri)
        {
            requested.add(uri);
            return List.of(Proxy.NO_PROXY);
        }

        @Override
        public void connectFailed(URI uri, SocketAddress address, IOException e)
        {
        }
    }

    /**
     * Tests that documents declaring the java.sun.com properties DTD, as written by Properties.storeToXML,
     * are parsed without any network access, for both the http and https system IDs.
     */
    @Test
    public void testSunDoctypeResolvesWithoutNetwork() throws IOException
    {
        Properties properties = new Properties();
        properties.setProperty("greeting", "Bonjour");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        properties.storeToXML(out, "written by Properties.storeToXML", StandardCharsets.UTF_8);
        String stored = out.toString(StandardCharsets.UTF_8);
        assertTrue(stored.contains("http://java.sun.com/dtd/properties.dtd"),
            "Properties.storeToXML no longer writes the expected DOCTYPE: " + stored);
        String https = stored.replace("http://java.sun.com/", "https://java.sun.com/");

        ProxySelector previous = ProxySelector.getDefault();
        RecordingProxySelector recorder = new RecordingProxySelector();
        ProxySelector.setDefault(recorder);
        try
        {
            for (String document : List.of(stored, https))
            {
                XMLResourceBundle bundle = assertDoesNotThrow(() ->
                    new XMLResourceBundle(new ByteArrayInputStream(document.getBytes(StandardCharsets.UTF_8))));
                assertEquals("Bonjour", bundle.getString("greeting"));
            }
        }
        finally
        {
            ProxySelector.setDefault(previous);
        }
        assertTrue(recorder.requested.isEmpty(), "Parsing made network requests: " + recorder.requested);
    }

    /**
     * Tests that a document declaring the java.sun.com properties DTD is validated against it, so typed
     * objects, which only the module's own DTD allows, are rejected, again without network access.
     */
    @Test
    public void testSunDoctypeRejectsTypedObjects()
    {
        InputStream inputStream = new ByteArrayInputStream(
                  ("<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                   "<!DOCTYPE properties SYSTEM \"http://java.sun.com/dtd/properties.dtd\">" +
                   "<properties>" +
                   "<entry key=\"key1\"><object type=\"dev.javai18n.core.test.SimpleAttributeCollection\">" +
                   "<entry key=\"name\">My name</entry></object></entry>" +
                   "</properties>").getBytes(StandardCharsets.UTF_8));
        ProxySelector previous = ProxySelector.getDefault();
        RecordingProxySelector recorder = new RecordingProxySelector();
        ProxySelector.setDefault(recorder);
        try
        {
            assertThrows(IOException.class, () -> { new XMLResourceBundle(inputStream); },
                "Exception not thrown");
        }
        finally
        {
            ProxySelector.setDefault(previous);
        }
        assertTrue(recorder.requested.isEmpty(), "Parsing made network requests: " + recorder.requested);
    }
}
