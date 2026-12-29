package com.izforge.izpack.installer.web;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.ServerSocket;
import java.net.URL;

import static org.junit.Assert.*;

public class WebAccessorConsoleTest
{
    private InputStream oldIn;
    private PrintStream oldOut;
    private ByteArrayOutputStream outContent;

    @Before
    public void setUp()
    {
        oldIn = System.in;
        oldOut = System.out;
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        System.setProperty("izpack.console.force", "true");
    }

    @After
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
        assertTrue("Output should contain 'Proxy Configuration', got: " + output, output.contains("Proxy Configuration"));
        assertTrue("Output should contain 'Host [', got: " + output, output.contains("Host ["));
        assertTrue("Output should contain 'Port [', got: " + output, output.contains("Port ["));
        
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
                "example.com", java.net.InetAddress.getByName("127.0.0.1"), 80, "http", "Auth needed", "scheme");
        
        assertNotNull(auth);
        assertEquals("user", auth.getUserName());
        assertEquals("pass", new String(auth.getPassword()));

        String output = outContent.toString();
        assertTrue("Output should contain 'Enter Password', got: " + output, output.contains("Enter Password"));
        assertTrue("Output should contain 'Name: ', got: " + output, output.contains("Name: "));
    }
}
