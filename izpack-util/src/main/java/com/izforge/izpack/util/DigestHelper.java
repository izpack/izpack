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
package com.izforge.izpack.util;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class DigestHelper
{
    public static String toHexString(byte[] bytes)
    {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes)
        {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1)
            {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    public static String calculateDigest(java.io.File file, String algorithm)
            throws IOException, NoSuchAlgorithmException
    {
        MessageDigest digest = MessageDigest.getInstance(algorithm);
        try (InputStream is = new java.io.FileInputStream(file))
        {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) > 0)
            {
                digest.update(buffer, 0, read);
            }
        }
        return toHexString(digest.digest());
    }
}
