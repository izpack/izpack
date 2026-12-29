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

import com.izforge.izpack.api.data.Pack;
import com.izforge.izpack.api.data.PackFile;
import com.izforge.izpack.api.exception.InstallerException;
import com.izforge.izpack.api.handler.Prompt;
import com.izforge.izpack.util.os.FileQueue;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * An unpacker for {@link Pack#loose loose} pack files.
 *
 * @author Tim Anderson
 */
public class LooseFileUnpacker extends FileUnpacker
{

    /**
     * The prompt to warn of missing files.
     */
    private final Prompt prompt;

    /**
     * The directory of the installation media. May be {@code null}
     */
    private final String mediaPath;

    /**
     * The logger.
     */
    private static final Logger logger = Logger.getLogger(LooseFileUnpacker.class.getName());

    /**
     * Constructs a <tt>LooseFileUnpacker</tt>.
     *
     * @param cancellable determines if unpacking should be cancelled
     * @param queue       the file queue. May be {@code null}
     * @param prompt      the prompt to warn of missing files
     */
    public LooseFileUnpacker(Cancellable cancellable, FileQueue queue, Prompt prompt)
    {
        this(cancellable, queue, prompt, null);
    }

    /**
     * Constructs a <tt>LooseFileUnpacker</tt>.
     *
     * @param cancellable determines if unpacking should be cancelled
     * @param queue       the file queue. May be {@code null}
     * @param prompt      the prompt to warn of missing files
     * @param mediaPath   the directory of the installation media. May be {@code null}
     */
    public LooseFileUnpacker(Cancellable cancellable, FileQueue queue, Prompt prompt,
            String mediaPath)
    {
        super(cancellable, queue);
        this.prompt = prompt;
        this.mediaPath = mediaPath;
    }

    /**
     * Unpacks a pack file.
     *
     * @param file            the pack file meta-data
     * @param packInputStream the pack input stream
     * @param target          the target
     * @throws IOException        for any I/O error
     * @throws InstallerException for any installer exception
     */
    @Override
    public void unpack(PackFile file, InputStream packInputStream, File target)
            throws IOException, InstallerException
    {
        // loose files are delivered with the installer, laid out by their relative path
        File resolvedFile = findDeliveredFile(file.getRelativeSourcePath());
        if (resolvedFile != null)
        {
            InputStream stream = null;
            try
            {
                stream = new FileInputStream(resolvedFile);
                // may have a different length & last modified than we had at compile time,
                // therefore we have to
                // build a new PackFile for the copy process...
                file = new PackFile(resolvedFile.getParentFile(), resolvedFile,
                        file.getTargetPath(), file.osConstraints(), file.override(),
                        file.overrideRenameTo(), file.blockable(), file.getAdditionals());

                copy(file, stream, target);
            }
            catch (IOException e)
            {
                logger.warning("Error when copying file " + resolvedFile + ": " + e);
            }
            finally
            {
                try
                {
                    if (stream != null) stream.close();
                }
                catch (IOException e)
                {
                    logger.warning("Error when closing stream: " + e);
                }
            }
        }
        else
        {
            // file not found. Since this file was loosely bundled, continue with the installation.
            String name = file.getRelativeSourcePath() != null ? file.getRelativeSourcePath()
                    : file.getTargetPath();
            logger.warning("Could not find loosely bundled file: " + name);
            if (prompt.confirm(Prompt.Type.WARNING, "File not found",
                    "Could not find loosely bundled file: " + name,
                    Prompt.Options.OK_CANCEL) == Prompt.Option.OK)
            {
                throw new InstallerException("Installation cancelled");
            }
        }
    }

    /**
     * Finds a file that was delivered with the installer.
     *
     * @param relativePath the path of the file relative to the base directory of the compilation.
     *                     May be {@code null}
     * @return the file, or {@code null} if it is in none of the directories
     */
    private File findDeliveredFile(String relativePath)
    {
        if (relativePath != null)
        {
            for (File directory : getDirectories())
            {
                File file = new File(directory, relativePath);
                if (file.exists())
                {
                    return file;
                }
            }
        }
        return null;
    }

    /**
     * Returns the directories to search for loose files.
     *
     * @return the directory given by the system property <em>looseFilesDir</em>. If there is none,
     *         the directory of the installation media, the directory of the installer and the
     *         current directory, in this order
     */
    private List<File> getDirectories()
    {
        List<File> directories = new ArrayList<>();
        String looseFilesDir = System.getProperty("looseFilesDir");
        if (looseFilesDir != null)
        {
            directories.add(new File(looseFilesDir));
        }
        else
        {
            if (mediaPath != null && !mediaPath.isEmpty())
            {
                directories.add(new File(mediaPath));
            }
            directories.add(InstallerLocation.getDirectory());
            directories.add(new File(System.getProperty("user.dir")));
        }
        return directories;
    }
}
