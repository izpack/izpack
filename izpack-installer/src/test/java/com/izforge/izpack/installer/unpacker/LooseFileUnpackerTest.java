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
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.izforge.izpack.api.data.Blockable;
import com.izforge.izpack.api.data.PackFile;
import com.izforge.izpack.api.handler.Prompt;
import com.izforge.izpack.util.os.FileQueue;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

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
    @AfterEach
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
        File target = getTargetFile(temporaryFolder.toFile());
        PackFile file = createLoosePackFile(target);
        File delivered = newFolder("delivered");
        write(delivered, "delivered");
        System.setProperty(LOOSE_FILES_DIR, delivered.getPath());

        new LooseFileUnpacker(getCancellable(), null, mock(Prompt.class)).unpack(file,
                mock(InputStream.class), target);

        assertThat(target).hasContent("delivered");
    }

    /**
     * Verifies that a file that was not delivered is reported.
     *
     * @throws Exception for any error
     */
    @Test
    public void reportsAFileThatWasNotDelivered() throws Exception
    {
        File target = getTargetFile(temporaryFolder.toFile());
        PackFile file = createLoosePackFile(target);
        System.setProperty(LOOSE_FILES_DIR, newFolder("delivered").getPath());
        Prompt prompt = mock(Prompt.class);

        new LooseFileUnpacker(getCancellable(), null, prompt).unpack(file, mock(InputStream.class),
                target);

        assertThat(target).doesNotExist();
        verify(prompt).confirm(eq(Prompt.Type.WARNING), anyString(), contains("a.txt"),
                any(Prompt.Options.class));
    }

    /**
     * Verifies that a file is taken from the directory of the installation media, if no directory
     * is given.
     *
     * @throws Exception for any error
     */
    @Test
    public void findsTheFileInTheDirectoryOfTheInstallationMedia() throws Exception
    {
        File target = getTargetFile(temporaryFolder.toFile());
        PackFile file = createLoosePackFile(target);
        File media = newFolder("media");
        write(media, "delivered");

        new LooseFileUnpacker(getCancellable(), null, mock(Prompt.class), media.getPath())
                .unpack(file, mock(InputStream.class), target);

        assertThat(target).hasContent("delivered");
    }

    /**
     * Verifies that a file is taken from the directory of the installer, if the installation media
     * are unknown.
     *
     * @param mediaPath the directory of the installation media
     * @throws Exception for any error
     */
    @ParameterizedTest
    @NullAndEmptySource
    public void findsTheFileBesideTheInstaller(String mediaPath) throws Exception
    {
        File target = getTargetFile(temporaryFolder.toFile());
        File installerDirectory = InstallerLocation.getDirectory();
        File delivered = new File(installerDirectory,
                "com/izforge/izpack/installer/unpacker/LooseFileUnpacker.class");
        PackFile file = createPackFile(installerDirectory, delivered, target,
                Blockable.BLOCKABLE_NONE);

        new LooseFileUnpacker(getCancellable(), null, mock(Prompt.class), mediaPath).unpack(file,
                mock(InputStream.class), target);

        checkTarget(delivered, target);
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
        File target = getTargetFile(temporaryFolder.toFile());
        PackFile file = createPackFile(installerDirectory, new File(installerDirectory, path),
                target, Blockable.BLOCKABLE_NONE);
        File media = newFolder("media");
        FileUtils.writeStringToFile(new File(media, path), "delivered", UTF_8);

        new LooseFileUnpacker(getCancellable(), null, mock(Prompt.class), media.getPath())
                .unpack(file, mock(InputStream.class), target);

        assertThat(target).hasContent("delivered");
    }

    /**
     * Verifies that a file is taken from the current directory, if it is neither on the
     * installation media nor beside the installer.
     *
     * @throws Exception for any error
     */
    @Test
    public void findsTheFileInTheCurrentDirectory() throws Exception
    {
        File target = getTargetFile(temporaryFolder.toFile());
        PackFile file = createLoosePackFile(target);
        File current = newFolder("current");
        write(current, "delivered");
        System.setProperty("user.dir", current.getPath());

        new LooseFileUnpacker(getCancellable(), null, mock(Prompt.class),
                newFolder("media").getPath()).unpack(file, mock(InputStream.class), target);

        assertThat(target).hasContent("delivered");
    }

    /**
     * Verifies that a file from outside the base directory of the compilation is reported, as it
     * has no relative path.
     *
     * @throws Exception for any error
     */
    @Test
    public void reportsAFileWithoutARelativePath() throws Exception
    {
        File outside = write(temporaryFolder.toFile(), "outside");
        File target = getTargetFile(temporaryFolder.toFile());
        PackFile file = createPackFile(newFolder("base"), outside, target,
                Blockable.BLOCKABLE_NONE);
        Prompt prompt = mock(Prompt.class);

        new LooseFileUnpacker(getCancellable(), null, prompt).unpack(file, mock(InputStream.class),
                target);

        assertThat(target).doesNotExist();
        verify(prompt).confirm(eq(Prompt.Type.WARNING), anyString(), contains(target.getName()),
                any(Prompt.Options.class));
    }

    private PackFile createLoosePackFile(File target) throws IOException
    {
        File base = newFolder("base");
        return createPackFile(base, write(base, "source"), target, Blockable.BLOCKABLE_NONE);
    }

    private File newFolder(String name) throws IOException
    {
        return Files.createDirectory(temporaryFolder.resolve(name)).toFile();
    }

    private static File write(File directory, String content) throws IOException
    {
        File file = new File(directory, "a.txt");
        FileUtils.writeStringToFile(file, content, UTF_8);
        return file;
    }

}
