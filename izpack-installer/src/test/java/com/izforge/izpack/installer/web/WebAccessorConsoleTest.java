/*
 * IzPack - Copyright 2027 Julien Ponge, All Rights Reserved.
 *
 * http://izpack.org/
 * http://izpack.codehaus.org/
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
package com.izforge.izpack.installer.web;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.URL;

import static org.junit.jupiter.api.Assertions.*;

public class WebAccessorConsoleTest
{
    private InputStream oldIn;
    private PrintStream oldOut;
    private ByteArrayOutputStream outContent;

    @BeforeEach
    public void setUp()
    {
        oldIn = System.in;
        oldOut = System.out;
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        System.setProperty("izpack.console.force", "true");
    }

    @AfterEach
    public void tearDown()
    {
        System.setIn(oldIn);
        System.setOut(oldOut);
        System.clearProperty("proxyHost");
        System.clearProperty("proxyPort");
        System.clearProperty("proxySet");
        System.clearProperty("izpack.console.force");
    }

    @Test
    public void testProxyInputFromConsole() throws Exception
    {
        // Mock System.in with host and port
        String input = "proxy.example.com\n8080\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        WebAccessor accessor = new WebAccessor(null);

        // Use a closed port to trigger ConnectException
        ServerSocket ss = new ServerSocket(0);
        int port = ss.getLocalPort();
        ss.close();
        URL url = new URL("http://127.0.0.1:" + port);

        try
        {
            accessor.openInputStream(url);
        }
        catch (IOException e)
        {
            // Expected to fail eventually because proxy.example.com:8080 is not a real proxy here
        }

        String output = outContent.toString();
        assertTrue(output.contains("Proxy Configuration"),
                "Output should contain 'Proxy Configuration', got: " + output);
        assertTrue(output.contains("Host ["), "Output should contain 'Host [', got: " + output);
        assertTrue(output.contains("Port ["), "Output should contain 'Port [', got: " + output);

        assertEquals("proxy.example.com", System.getProperty("proxyHost"));
        assertEquals("8080", System.getProperty("proxyPort"));
        assertEquals("true", System.getProperty("proxySet"));
    }

    @Test
    public void testAuthenticationInputFromConsole() throws Exception
    {
        // Mock System.in with name and password
        String input = "user\npass\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        new WebAccessor(null); // Register the authenticator

        java.net.PasswordAuthentication auth = java.net.Authenticator.requestPasswordAuthentication(
                "example.com", java.net.InetAddress.getByName("127.0.0.1"), 80, "http",
                "Auth needed", "scheme");

        assertNotNull(auth);
        assertEquals("user", auth.getUserName());
        assertEquals("pass", new String(auth.getPassword()));

        String output = outContent.toString();
        assertTrue(output.contains("Enter Password"),
                "Output should contain 'Enter Password', got: " + output);
        assertTrue(output.contains("Name: "), "Output should contain 'Name: ', got: " + output);
    }
}
