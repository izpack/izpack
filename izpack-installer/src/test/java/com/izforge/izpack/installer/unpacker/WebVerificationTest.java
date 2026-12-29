package com.izforge.izpack.installer.unpacker;

import com.izforge.izpack.api.data.*;
import com.izforge.izpack.api.exception.ResourceException;
import com.izforge.izpack.api.resource.Messages;
import com.izforge.izpack.api.resource.Resources;
import com.izforge.izpack.api.rules.RulesEngine;
import com.izforge.izpack.installer.unpacker.AbstractPackResources;
import com.izforge.izpack.util.DigestHelper;
import com.izforge.izpack.util.Platform;
import com.izforge.izpack.api.data.Variables;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static org.junit.Assert.assertThrows;

public class WebVerificationTest
{
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    private InstallData installData;
    private Resources resources;
    private AbstractPackResources packResources;
    private List<Pack> packs;

    @Before
    public void setUp()
    {
        installData = new InstallData() {
            @Override public void setVariable(String name, String value) {}
            @Override public String getVariable(String name) { return null; }
            @Override public void refreshVariables() {}
            @Override public Variables getVariables() { return null; }
            @Override public void setInstallPath(String path) {}
            @Override public String getInstallPath() { return null; }
            @Override public void setDefaultInstallPath(String path) {}
            @Override public String getDefaultInstallPath() { return null; }
            @Override public void setMediaPath(String path) {}
            @Override public String getMediaPath() { return null; }
            @Override public RulesEngine getRules() { return null; }
            @Override public Locale getLocale() { return null; }
            @Override public String getLocaleISO3() { return null; }
            @Override public String getLocaleISO2() { return null; }
            @Override public Messages getMessages() { return null; }
            @Override public Info getInfo() { return new Info(); }
            @Override public Platform getPlatform() { return null; }
            @Override public List<Pack> getAllPacks() { return packs; }
            @Override public List<Pack> getAvailablePacks() { return packs; }
            @Override public List<Pack> getSelectedPacks() { return packs; }
            @Override public void setSelectedPacks(List<Pack> selectedPacks) {}
            @Override public List<Panel> getPanelsOrder() { return null; }
            @Override public boolean isCanClose() { return false; }
            @Override public boolean isInstallSuccess() { return false; }
            @Override public void setInstallSuccess(boolean success) {}
            @Override public boolean isRebootNecessary() { return false; }
            @Override public void setRebootNecessary(boolean reboot) {}
            @Override public com.izforge.izpack.api.adaptator.IXMLElement getInstallationRecord() { return null; }
            @Override public List<InstallerRequirement> getInstallerRequirements() { return null; }
            @Override public List<DynamicInstallerRequirementValidator> getDynamicInstallerRequirements() { return null; }
            @Override public void setAttribute(String name, Object value) {}
            @Override public Object getAttribute(String name) { return null; }
        };
        resources = null;
        packResources = new AbstractPackResources(resources, installData)
        {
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
        File file = temporaryFolder.newFile("test.jar");
        try (FileOutputStream fos = new FileOutputStream(file))
        {
            fos.write(content);
        }

        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        String digest = DigestHelper.toHexString(md.digest(content));

        Pack pack = new Pack(packName, null, null, null, null, true, true, false, null, true, content.length);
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
        File file = temporaryFolder.newFile("test.jar");
        try (FileOutputStream fos = new FileOutputStream(file))
        {
            fos.write(substitutedContent);
        }

        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        String digest = DigestHelper.toHexString(md.digest(content));

        Pack pack = new Pack(packName, null, null, null, null, true, true, false, null, true, content.length);
        pack.setDigest(digest);

        packs = Collections.singletonList(pack);

        assertThrows(ResourceException.class, () -> {
            packResources.verifyPack(packName, file);
        });
    }

    @Test
    public void testNoDigestSucceeds() throws Exception
    {
        // For backward compatibility, if no digest is present, it should succeed (or at least not fail verification)
        String packName = "testPack";
        byte[] content = "test content".getBytes(StandardCharsets.UTF_8);
        File file = temporaryFolder.newFile("test.jar");
        try (FileOutputStream fos = new FileOutputStream(file))
        {
            fos.write(content);
        }

        Pack pack = new Pack(packName, null, null, null, null, true, true, false, null, true, content.length);
        pack.setDigest(null);

        packs = Collections.singletonList(pack);

        // Should not throw
        packResources.verifyPack(packName, file);
    }
}
