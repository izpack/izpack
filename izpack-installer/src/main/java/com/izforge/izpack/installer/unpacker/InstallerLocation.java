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

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.CodeSource;

/**
 * Determines where the running installer is located.
 */
public final class InstallerLocation
{

    private InstallerLocation()
    {
    }

    /**
     * Returns the directory the installer is located in.
     *
     * @return the directory of the installer, or the user directory, if the installer location
     *         can't be determined
     */
    public static File getDirectory()
    {
        try
        {
            CodeSource codeSource = InstallerLocation.class.getProtectionDomain().getCodeSource();
            if (codeSource != null)
            {
                URI uri = codeSource.getLocation().toURI();
                if ("file".equals(uri.getScheme()))
                {
                    File location = new File(uri.getSchemeSpecificPart()).getAbsoluteFile();
                    return location.isFile() ? location.getParentFile() : location;
                }
            }
        }
        catch (URISyntaxException exception)
        {
            // ignore
        }
        return new File(System.getProperty("user.dir"));
    }
}
