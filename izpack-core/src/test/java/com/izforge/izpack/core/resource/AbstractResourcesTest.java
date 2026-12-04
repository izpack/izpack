package com.izforge.izpack.core.resource;

import com.izforge.izpack.api.data.Pack;
import com.izforge.izpack.api.exception.ResourceException;
import com.izforge.izpack.api.exception.ResourceNotFoundException;
import org.apache.commons.io.output.ByteArrayOutputStream;
import org.junit.Test;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link AbstractResources} class.
 */
public class AbstractResourcesTest
{
    @Test
    public void testGetObjectAllowed() throws Exception
    {
        TestResources resources = new TestResources();
        
        // java.lang.String is allowed
        resources.addResource("string", "test string");
        assertEquals("test string", resources.getObject("string"));
        
        // java.util.ArrayList is allowed
        List<String> list = new ArrayList<>();
        list.add("item");
        resources.addResource("list", list);
        assertEquals(list, resources.getObject("list"));
    }

    @Test
    public void testGetObjectIzPackClassAllowed() throws Exception
    {
        TestResources resources = new TestResources();

        Pack pack = new Pack("testPack", null, "desc", null, null, true, true, false, null, true, 1024);
        resources.addResource("pack", pack);
        Pack result = (Pack) resources.getObject("pack");
        assertEquals("testPack", result.getName());
    }

    @Test(expected = ResourceException.class)
    public void testGetObjectDisallowed() throws Exception
    {
        TestResources resources = new TestResources();
        
        // File is NOT in the allowed list
        resources.addResource("file", new File("test"));
        resources.getObject("file");
    }

    private static class TestResources extends AbstractResources
    {
        private Map<String, byte[]> resources = new HashMap<>();

        public void addResource(String name, Object object) throws IOException
        {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ObjectOutputStream oout = new ObjectOutputStream(out);
            oout.writeObject(object);
            oout.close();
            resources.put(name, out.toByteArray());
        }

        @Override
        public InputStream getInputStream(String name)
        {
            byte[] data = resources.get(name);
            if (data == null)
            {
                throw new ResourceNotFoundException("Resource not found: " + name);
            }
            return new ByteArrayInputStream(data);
        }
    }
}
