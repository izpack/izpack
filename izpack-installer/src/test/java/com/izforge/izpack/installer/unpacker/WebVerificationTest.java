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
package com.izforge.izpack.installer.unpacker;

import com.izforge.izpack.api.data.DynamicInstallerRequirementValidator;
import com.izforge.izpack.api.data.Info;
import com.izforge.izpack.api.data.InstallData;
import com.izforge.izpack.api.data.InstallerRequirement;
import com.izforge.izpack.api.data.Pack;
import com.izforge.izpack.api.data.Panel;
import com.izforge.izpack.api.data.Variables;
import com.izforge.izpack.api.exception.ResourceException;
import com.izforge.izpack.api.resource.Messages;
import com.izforge.izpack.api.resource.Resources;
import com.izforge.izpack.api.rules.RulesEngine;
import com.izforge.izpack.util.DigestHelper;
import com.izforge.izpack.util.Platform;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class WebVerificationTest
{
    @TempDir
    public Path temporaryFolder;

    private InstallData installData;
    private Resources resources;
    private AbstractPackResources packResources;
    private List<Pack> packs;

    @BeforeEach
    public void setUp()
    {
        installData = new InstallData() {
            @Override
            public void setVariable(String name, String value)
            {
            }

            @Override
            public String getVariable(String name)
            {
                return null;
            }

            @Override
            public void refreshVariables()
            {
            }

            @Override
            public Variables getVariables()
            {
                return null;
            }

            @Override
            public void setInstallPath(String path)
            {
            }

            @Override
            public String getInstallPath()
            {
                return null;
            }

            @Override
            public void setDefaultInstallPath(String path)
            {
            }

            @Override
            public String getDefaultInstallPath()
            {
                return null;
            }

            @Override
            public void setMediaPath(String path)
            {
            }

            @Override
            public String getMediaPath()
            {
                return null;
            }

            @Override
            public RulesEngine getRules()
            {
                return null;
            }

            @Override
            public Locale getLocale()
            {
                return null;
            }

            @Override
            public String getLocaleISO3()
            {
                return null;
            }

            @Override
            public String getLocaleISO2()
            {
                return null;
            }

            @Override
            public Messages getMessages()
            {
                return null;
            }

            @Override
            public Info getInfo()
            {
                return new Info();
            }

            @Override
            public Platform getPlatform()
            {
                return null;
            }

            @Override
            public List<Pack> getAllPacks()
            {
                return packs;
            }

            @Override
            public List<Pack> getAvailablePacks()
            {
                return packs;
            }

            @Override
            public List<Pack> getSelectedPacks()
            {
                return packs;
            }

            @Override
            public void setSelectedPacks(List<Pack> selectedPacks)
            {
            }

            @Override
            public List<Panel> getPanelsOrder()
            {
                return null;
            }

            @Override
            public boolean isCanClose()
            {
                return false;
            }

            @Override
            public boolean isInstallSuccess()
            {
                return false;
            }

            @Override
            public void setInstallSuccess(boolean success)
            {
            }

            @Override
            public boolean isRebootNecessary()
            {
                return false;
            }

            @Override
            public void setRebootNecessary(boolean reboot)
            {
            }

            @Override
            public com.izforge.izpack.api.adaptator.IXMLElement getInstallationRecord()
            {
                return null;
            }

            @Override
            public List<InstallerRequirement> getInstallerRequirements()
            {
                return null;
            }

            @Override
            public List<DynamicInstallerRequirementValidator> getDynamicInstallerRequirements()
            {
                return null;
            }

            @Override
            public void setAttribute(String name, Object value)
            {
            }

            @Override
            public Object getAttribute(String name)
            {
                return null;
            }
        };
        resources = null;
        packResources = new AbstractPackResources(resources, installData) {
            @Override
            protected InputStream getWebPackStream(String name, String webDirURL)
            {
                return null;
            }
        };
    }

    @Test
    public void testVerificationSucceeds() throws Exception
    {
        String packName = "testPack";
        byte[] content = "test content".getBytes(StandardCharsets.UTF_8);
        File file = temporaryFolder.resolve("test.jar").toFile();
        try (FileOutputStream fos = new FileOutputStream(file))
        {
            fos.write(content);
        }

        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        String digest = DigestHelper.toHexString(md.digest(content));

        Pack pack = new Pack(packName, null, null, null, null, true, true, false, null, true,
                content.length);
        pack.setDigest(digest);

        packs = Collections.singletonList(pack);

        // Should not throw
        packResources.verifyPack(packName, file);
    }

    @Test
    public void testVerificationFails() throws Exception
    {
        String packName = "testPack";
        byte[] content = "test content".getBytes(StandardCharsets.UTF_8);
        byte[] substitutedContent = "substituted content".getBytes(StandardCharsets.UTF_8);
        File file = temporaryFolder.resolve("test.jar").toFile();
        try (FileOutputStream fos = new FileOutputStream(file))
        {
            fos.write(substitutedContent);
        }

        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        String digest = DigestHelper.toHexString(md.digest(content));

        Pack pack = new Pack(packName, null, null, null, null, true, true, false, null, true,
                content.length);
        pack.setDigest(digest);

        packs = Collections.singletonList(pack);

        assertThrows(ResourceException.class, () -> {
            packResources.verifyPack(packName, file);
        });
    }

    @Test
    public void testNoDigestSucceeds() throws Exception
    {
        // For backward compatibility, if no digest is present, it should succeed (or at least not
        // fail verification)
        String packName = "testPack";
        byte[] content = "test content".getBytes(StandardCharsets.UTF_8);
        File file = temporaryFolder.resolve("test.jar").toFile();
        try (FileOutputStream fos = new FileOutputStream(file))
        {
            fos.write(content);
        }

        Pack pack = new Pack(packName, null, null, null, null, true, true, false, null, true,
                content.length);
        pack.setDigest(null);

        packs = Collections.singletonList(pack);

        // Should not throw
        packResources.verifyPack(packName, file);
    }
}
