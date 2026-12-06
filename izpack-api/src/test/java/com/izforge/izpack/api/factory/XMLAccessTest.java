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
package com.izforge.izpack.api.factory;

import org.junit.Test;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.TransformerFactory;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class XMLAccessTest
{
    @Test
    public void testTransformerFactorySecuritySettings()
    {
        TransformerFactory factory = XMLAccess.transformerFactory();
        assertNotNull(factory);
        assertTrue("Secure processing should be enabled", factory.getFeature(XMLConstants.FEATURE_SECURE_PROCESSING));
        assertEquals("Access external DTD should be empty", "", factory.getAttribute(XMLConstants.ACCESS_EXTERNAL_DTD));
        assertEquals("Access external stylesheet should be empty", "", factory.getAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET));
    }

    @Test
    public void testDocumentBuilderFactorySecuritySettings() throws Exception
    {
        DocumentBuilderFactory factory = XMLAccess.documentBuilderFactory();
        assertNotNull(factory);
        assertTrue("Secure processing should be enabled", factory.getFeature(XMLConstants.FEATURE_SECURE_PROCESSING));
        assertTrue("Disallow doctype decl should be enabled", factory.getFeature("http://apache.org/xml/features/disallow-doctype-decl"));
        assertFalse("External general entities should be disabled", factory.getFeature("http://xml.org/sax/features/external-general-entities"));
        assertFalse("External parameter entities should be disabled", factory.getFeature("http://xml.org/sax/features/external-parameter-entities"));
        assertEquals("Access external DTD should be disabled", "", factory.getAttribute(XMLConstants.ACCESS_EXTERNAL_DTD));
        assertEquals("Access external schema should be disabled", "", factory.getAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA));
        assertFalse("XIncludeAware should be false", factory.isXIncludeAware());
        assertFalse("ExpandEntityReferences should be false", factory.isExpandEntityReferences());
    }

    @Test
    public void testSaxParserFactorySecuritySettings() throws Exception
    {
        SAXParserFactory factory = XMLAccess.saxParserFactory();
        assertNotNull(factory);
        assertTrue("Secure processing should be enabled", factory.getFeature(XMLConstants.FEATURE_SECURE_PROCESSING));
        assertTrue("Disallow doctype decl should be enabled", factory.getFeature("http://apache.org/xml/features/disallow-doctype-decl"));
        assertFalse("External general entities should be disabled", factory.getFeature("http://xml.org/sax/features/external-general-entities"));
        assertFalse("External parameter entities should be disabled", factory.getFeature("http://xml.org/sax/features/external-parameter-entities"));
    }
}
