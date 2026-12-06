/*
 * IzPack - Copyright 2026-2027 Julien Ponge, All Rights Reserved.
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
package com.izforge.izpack.core.resource;

import com.izforge.izpack.api.data.Pack;
import com.izforge.izpack.api.exception.ResourceException;
import com.izforge.izpack.api.exception.ResourceNotFoundException;
import org.apache.commons.io.output.ByteArrayOutputStream;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
        assertThat(resources.getObject("string")).isEqualTo("test string");

        // java.util.ArrayList is allowed
        List<String> list = new ArrayList<>();
        list.add("item");
        resources.addResource("list", list);
        assertThat(resources.getObject("list")).isEqualTo(list);
    }

    @Test
    public void testGetObjectIzPackClassAllowed() throws Exception
    {
        TestResources resources = new TestResources();

        Pack pack = new Pack("testPack", null, "desc", null, null, true, true, false, null, true,
                1024);
        resources.addResource("pack", pack);
        Pack result = (Pack) resources.getObject("pack");
        assertThat(result.getName()).isEqualTo("testPack");
    }

    @Test
    public void testGetObjectDisallowed() throws Exception
    {
        TestResources resources = new TestResources();

        // File is NOT in the allowed list
        resources.addResource("file", new File("test"));
        assertThatThrownBy(() -> resources.getObject("file")).isInstanceOf(ResourceException.class);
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
