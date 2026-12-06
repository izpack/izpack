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
package com.izforge.izpack.installer.unpacker;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.izforge.izpack.api.data.Info;
import com.izforge.izpack.api.resource.Resources;
import com.izforge.izpack.core.data.DefaultVariables;
import com.izforge.izpack.installer.data.InstallData;
import com.izforge.izpack.util.Platforms;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.JarOutputStream;
import java.util.zip.ZipEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests where the {@link PackResources} of an installer with a web directory take a pack from.
 */
public class PackResourcesTest
{

    /**
     * Temporary folder.
     */
    @TempDir
    public Path temporaryFolder;

    /**
     * The installation data.
     */
    private InstallData installData;

    /**
     * Sets up an installer that was compiled as <em>sample.jar</em>, with its pack in the web
     * directory.
     *
     * @throws IOException for any I/O error
     */
    @BeforeEach
    public void setUp() throws IOException
    {
        File base = newFolder("base");
        writePack(base, "source");
        File web = newFolder("web");
        writePack(web, "web");
        Info info = new Info();
        info.setInstallerBase(new File(base, "sample").getPath());
        info.setWebDirURL("file:" + web.toURI().getPath().replaceAll("/$", ""));
        installData = new InstallData(new DefaultVariables(), Platforms.LINUX);
        installData.setInfo(info);
        installData.setInstallPath(temporaryFolder.resolve("install").toString());
    }

    /**
     * Verifies that a pack that is not beside the installer is downloaded. Only for the console, as
     * the download of the GUI installer opens windows.
     *
     * @throws IOException for any I/O error
     */
    @Test
    public void downloadsThePackThatIsNotBesideTheInstaller() throws IOException
    {
        assertThat(readPack(new ConsolePackResources(mock(Resources.class), installData)))
                .isEqualTo("web");
    }

    /**
     * Verifies that a console installer takes the pack that was delivered with it.
     *
     * @throws IOException for any I/O error
     */
    @Test
    public void takesThePackBesideTheConsoleInstaller() throws IOException
    {
        File delivered = deliver();

        assertThat(readPack(new ConsolePackResources(mock(Resources.class), installData) {
            @Override
            protected File getInstallerDirectory()
            {
                return delivered;
            }
        })).isEqualTo("delivered");
    }

    /**
     * Verifies that a GUI installer takes the pack that was delivered with it.
     *
     * @throws IOException for any I/O error
     */
    @Test
    public void takesThePackBesideTheGUIInstaller() throws IOException
    {
        File delivered = deliver();

        assertThat(readPack(new GUIPackResources(mock(Resources.class), installData) {
            @Override
            protected File getInstallerDirectory()
            {
                return delivered;
            }
        })).isEqualTo("delivered");
    }

    private File newFolder(String name) throws IOException
    {
        return Files.createDirectory(temporaryFolder.resolve(name)).toFile();
    }

    private File deliver() throws IOException
    {
        File delivered = newFolder("delivered");
        writePack(delivered, "delivered");
        return delivered;
    }

    private static String readPack(PackResources resources) throws IOException
    {
        try (InputStream pack = resources.getPackStream("base"))
        {
            return new String(pack.readAllBytes(), UTF_8);
        }
    }

    private static void writePack(File directory, String content) throws IOException
    {
        try (JarOutputStream jar = new JarOutputStream(
                new FileOutputStream(new File(directory, "sample.pack-base.jar"))))
        {
            jar.putNextEntry(new ZipEntry("packs/pack-base"));
            jar.write(content.getBytes(UTF_8));
            jar.closeEntry();
        }
    }
}
