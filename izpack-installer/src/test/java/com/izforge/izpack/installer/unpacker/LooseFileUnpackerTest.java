/*
 * IzPack - Copyright 2001-2012 Julien Ponge, All Rights Reserved.
 *
 * http://izpack.org/
 * http://izpack.codehaus.org/
 *
 * Copyright 2012 Tim Anderson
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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.contains;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import org.apache.commons.io.FileUtils;
import org.junit.After;
import org.junit.Test;

import com.izforge.izpack.api.data.Blockable;
import com.izforge.izpack.api.data.PackFile;
import com.izforge.izpack.api.handler.Prompt;
import com.izforge.izpack.util.os.FileQueue;

/**
 * Tests the {@link LooseFileUnpacker} class.
 *
 * @author Tim Anderson
 */
public class LooseFileUnpackerTest extends AbstractFileUnpackerTest
{

    /**
     * The system property that names the directory of the loose files.
     */
    private static final String LOOSE_FILES_DIR = "looseFilesDir";

    /**
     * The current directory of the tests.
     */
    private final String userDir = System.getProperty("user.dir");

    /**
     * Helper to create an unpacker.
     *
     * @param sourceDir the source directory
     * @param queue     the file queue. May be {@code null}
     * @return a new unpacker
     */
    @Override
    protected FileUnpacker createUnpacker(File sourceDir, FileQueue queue)
    {
        Prompt prompt = mock(Prompt.class);
        return new LooseFileUnpacker(getCancellable(), queue, prompt, sourceDir.getPath());
    }

    /**
     * Restores the directory of the loose files and the current directory.
     */
    @After
    public void restoreDirectories()
    {
        System.clearProperty(LOOSE_FILES_DIR);
        System.setProperty("user.dir", userDir);
    }

    /**
     * Verifies that a file is taken from the directory given by the system property.
     *
     * @throws Exception for any error
     */
    @Test
    public void findsTheFileInTheLooseFilesDir() throws Exception
    {
        File target = getTargetFile(temporaryFolder.getRoot());
        PackFile file = createLoosePackFile(target);
        File delivered = temporaryFolder.newFolder("delivered");
        write(delivered, "delivered");
        System.setProperty(LOOSE_FILES_DIR, delivered.getPath());

        new LooseFileUnpacker(getCancellable(), null, mock(Prompt.class)).unpack(file, mock(InputStream.class), target);

        assertEquals("delivered", FileUtils.readFileToString(target, UTF_8));
    }

    /**
     * Verifies that a file that was not delivered is reported.
     *
     * @throws Exception for any error
     */
    @Test
    public void reportsAFileThatWasNotDelivered() throws Exception
    {
        File target = getTargetFile(temporaryFolder.getRoot());
        PackFile file = createLoosePackFile(target);
        System.setProperty(LOOSE_FILES_DIR, temporaryFolder.newFolder("delivered").getPath());
        Prompt prompt = mock(Prompt.class);

        new LooseFileUnpacker(getCancellable(), null, prompt).unpack(file, mock(InputStream.class), target);

        assertFalse(target.exists());
        verify(prompt).confirm(eq(Prompt.Type.WARNING), anyString(), contains("a.txt"), any(Prompt.Options.class));
    }

    /**
     * Verifies that a file is taken from the directory of the installation media, if no directory is given.
     *
     * @throws Exception for any error
     */
    @Test
    public void findsTheFileInTheDirectoryOfTheInstallationMedia() throws Exception
    {
        File target = getTargetFile(temporaryFolder.getRoot());
        PackFile file = createLoosePackFile(target);
        File media = temporaryFolder.newFolder("media");
        write(media, "delivered");

        new LooseFileUnpacker(getCancellable(), null, mock(Prompt.class), media.getPath())
                .unpack(file, mock(InputStream.class), target);

        assertEquals("delivered", FileUtils.readFileToString(target, UTF_8));
    }

    /**
     * Verifies that a file is taken from the directory of the installer, if the installation media are unknown.
     *
     * @throws Exception for any error
     */
    @Test
    public void findsTheFileBesideTheInstaller() throws Exception
    {
        for (String mediaPath : new String[] {null, ""})
        {
            File target = getTargetFile(temporaryFolder.newFolder());
            File installerDirectory = InstallerLocation.getDirectory();
            File delivered = new File(installerDirectory,
                                      "com/izforge/izpack/installer/unpacker/LooseFileUnpacker.class");
            PackFile file = createPackFile(installerDirectory, delivered, target, Blockable.BLOCKABLE_NONE);

            new LooseFileUnpacker(getCancellable(), null, mock(Prompt.class), mediaPath)
                    .unpack(file, mock(InputStream.class), target);

            checkTarget(delivered, target);
        }
    }

    /**
     * Verifies that the installation media come before the directory of the installer.
     *
     * @throws Exception for any error
     */
    @Test
    public void prefersTheInstallationMediaToTheDirectoryOfTheInstaller() throws Exception
    {
        String path = "com/izforge/izpack/installer/unpacker/LooseFileUnpacker.class";
        File installerDirectory = InstallerLocation.getDirectory();
        File target = getTargetFile(temporaryFolder.getRoot());
        PackFile file = createPackFile(installerDirectory, new File(installerDirectory, path), target,
                                       Blockable.BLOCKABLE_NONE);
        File media = temporaryFolder.newFolder("media");
        FileUtils.writeStringToFile(new File(media, path), "delivered", UTF_8);

        new LooseFileUnpacker(getCancellable(), null, mock(Prompt.class), media.getPath())
                .unpack(file, mock(InputStream.class), target);

        assertEquals("delivered", FileUtils.readFileToString(target, UTF_8));
    }

    /**
     * Verifies that a file is taken from the current directory, if it is neither on the installation media nor beside
     * the installer.
     *
     * @throws Exception for any error
     */
    @Test
    public void findsTheFileInTheCurrentDirectory() throws Exception
    {
        File target = getTargetFile(temporaryFolder.getRoot());
        PackFile file = createLoosePackFile(target);
        File current = temporaryFolder.newFolder("current");
        write(current, "delivered");
        System.setProperty("user.dir", current.getPath());

        new LooseFileUnpacker(getCancellable(), null, mock(Prompt.class), temporaryFolder.newFolder("media").getPath())
                .unpack(file, mock(InputStream.class), target);

        assertEquals("delivered", FileUtils.readFileToString(target, UTF_8));
    }

    /**
     * Verifies that a file from outside the base directory of the compilation is reported, as it has no relative path.
     *
     * @throws Exception for any error
     */
    @Test
    public void reportsAFileWithoutARelativePath() throws Exception
    {
        File outside = write(temporaryFolder.getRoot(), "outside");
        File target = getTargetFile(temporaryFolder.getRoot());
        PackFile file = createPackFile(temporaryFolder.newFolder("base"), outside, target, Blockable.BLOCKABLE_NONE);
        Prompt prompt = mock(Prompt.class);

        new LooseFileUnpacker(getCancellable(), null, prompt).unpack(file, mock(InputStream.class), target);

        assertFalse(target.exists());
        verify(prompt).confirm(eq(Prompt.Type.WARNING), anyString(), contains(target.getName()),
                               any(Prompt.Options.class));
    }

    private PackFile createLoosePackFile(File target) throws IOException
    {
        File base = temporaryFolder.newFolder("base");
        return createPackFile(base, write(base, "source"), target, Blockable.BLOCKABLE_NONE);
    }

    private static File write(File directory, String content) throws IOException
    {
        File file = new File(directory, "a.txt");
        FileUtils.writeStringToFile(file, content, UTF_8);
        return file;
    }

}
