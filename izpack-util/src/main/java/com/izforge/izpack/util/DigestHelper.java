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

    public static String calculateDigest(java.io.File file, String algorithm) throws IOException, NoSuchAlgorithmException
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
