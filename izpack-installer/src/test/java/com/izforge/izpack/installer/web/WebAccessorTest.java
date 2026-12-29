package com.izforge.izpack.installer.web;

import org.junit.Test;

import java.io.IOException;
import java.net.URL;

import static org.junit.Assert.assertThrows;

public class WebAccessorTest
{
    @Test
    public void testOpenInputStreamThrowsOnFailure() throws Exception
    {
        WebAccessor accessor = new WebAccessor(null);
        // Using a non-existent host/port should cause an IOException
        URL url = new URL("http://127.0.0.1:1"); 
        
        assertThrows(IOException.class, () -> {
            accessor.openInputStream(url);
        });
    }
}
