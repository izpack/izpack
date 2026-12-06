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

import static com.izforge.izpack.api.factory.XMLAccess.documentBuilderFactory;
import static com.izforge.izpack.api.factory.XMLAccess.saxParserFactory;
import static com.izforge.izpack.api.factory.XMLAccess.transformerFactory;
import static org.assertj.core.api.Assertions.assertThat;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.TransformerFactory;
import org.junit.jupiter.api.Test;

public class XMLAccessTest
{
    @Test
    public void testTransformerFactorySecuritySettings()
    {
        TransformerFactory factory = transformerFactory();
        assertThat(factory).isNotNull();
        assertThat(factory.getFeature(XMLConstants.FEATURE_SECURE_PROCESSING))
                .as("Secure processing should be enabled").isTrue();
        assertThat(factory.getAttribute(XMLConstants.ACCESS_EXTERNAL_DTD))
                .as("Access external DTD should be empty").isEqualTo("");
        assertThat(factory.getAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET))
                .as("Access external stylesheet should be empty").isEqualTo("");
    }

    @Test
    public void testDocumentBuilderFactorySecuritySettings() throws Exception
    {
        DocumentBuilderFactory factory = documentBuilderFactory();
        assertThat(factory).isNotNull();
        assertThat(factory.getFeature(XMLConstants.FEATURE_SECURE_PROCESSING))
                .as("Secure processing should be enabled").isTrue();
        assertThat(factory.getFeature("http://apache.org/xml/features/disallow-doctype-decl"))
                .as("Disallow doctype decl should be enabled").isTrue();
        assertThat(factory.getFeature("http://xml.org/sax/features/external-general-entities"))
                .as("External general entities should be disabled").isFalse();
        assertThat(factory.getFeature("http://xml.org/sax/features/external-parameter-entities"))
                .as("External parameter entities should be disabled").isFalse();
        assertThat(factory.getAttribute(XMLConstants.ACCESS_EXTERNAL_DTD))
                .as("Access external DTD should be empty").isEqualTo("");
        assertThat(factory.getAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA))
                .as("Access external schema should be empty").isEqualTo("");
        assertThat(factory.isXIncludeAware()).as("XIncludeAware should be false").isFalse();
        assertThat(factory.isExpandEntityReferences()).as("ExpandEntityReferences should be false")
                .isFalse();
    }

    @Test
    public void testSaxParserFactorySecuritySettings() throws Exception
    {
        SAXParserFactory factory = saxParserFactory();
        assertThat(factory).isNotNull();
        assertThat(factory.getFeature(XMLConstants.FEATURE_SECURE_PROCESSING))
                .as("Secure processing should be enabled").isTrue();
        assertThat(factory.getFeature("http://apache.org/xml/features/disallow-doctype-decl"))
                .as("Disallow doctype decl should be enabled").isTrue();
        assertThat(factory.getFeature("http://xml.org/sax/features/external-general-entities"))
                .as("External general entities should be disabled").isFalse();
        assertThat(factory.getFeature("http://xml.org/sax/features/external-parameter-entities"))
                .as("External parameter entities should be disabled").isFalse();
    }
}
