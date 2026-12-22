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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import dev.javai18n.core.AssociativeResourceBundleControlProvider;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import org.junit.jupiter.api.Test;

/**
 * End-to-end tests of the class-path bundle-suffix system property. The property is read once per JVM, when
 * the library's ResourceBundleControlProvider is initialized, so each test runs CustomSuffixApp in a new JVM
 * on this JVM's class path.
 */
public class TestClassPathSuffix
{
    private static final String CUSTOM_VALUE = "Value for key1 from CustomSuffixStrings.json for root locale.";

    private static final String DEFAULT_VALUE =
            "Value for key2 from LocalizableSub3Bundle.properties for root locale.";

    /**
     * Tests that, with the property set, a Localizable finds a bundle that uses the configured suffix and one
     * that uses the default suffix.
     *
     * @throws Exception if the child JVM cannot be run.
     */
    @Test
    public void testSuffixPropertySet() throws Exception
    {
        assumeFalse(this.getClass().getModule().isNamed(), "The suffix property applies only on the class path");
        List<String> output = runApp("-D" + AssociativeResourceBundleControlProvider.SUFFIX_PROPERTY + "=Strings");
        assertEquals(List.of(CUSTOM_VALUE, DEFAULT_VALUE), output);
    }

    /**
     * Tests that, without the property, only bundles that use the default suffix are found.
     *
     * @throws Exception if the child JVM cannot be run.
     */
    @Test
    public void testSuffixPropertyUnset() throws Exception
    {
        assumeFalse(this.getClass().getModule().isNamed(), "The suffix property applies only on the class path");
        List<String> output = runApp();
        assertEquals(List.of("missing", DEFAULT_VALUE), output);
    }

    private List<String> runApp(String... jvmOptions) throws IOException, InterruptedException
    {
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add("-Duser.language=en");
        command.add("-Duser.country=US");
        command.addAll(List.of(jvmOptions));
        command.add(CustomSuffixApp.class.getName());

        Process process = new ProcessBuilder(command)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8)))
        {
            String line;
            while (null != (line = reader.readLine()))
            {
                lines.add(line);
            }
        }
        assertTrue(process.waitFor(60, TimeUnit.SECONDS), "CustomSuffixApp did not finish");
        assertEquals(0, process.exitValue(), "CustomSuffixApp failed: " + lines);
        return lines;
    }
}
