package com.izforge.izpack.installer.web;

import java.net.InetAddress;
import java.net.PasswordAuthentication;

/**
 * Interface for handling authentication and proxy settings during web access.
 */
public interface WebAccessorAuthenticator
{
    /**
     * Get password authentication for the given prompt and address.
     *
     * @param prompt the prompt
     * @param addr   the address
     * @return the password authentication, or null if cancelled
     */
    PasswordAuthentication getPasswordAuthentication(String prompt, InetAddress addr);

    /**
     * Ask the user for proxy settings.
     *
     * @param errorMessage the error message from the failed connection attempt
     * @return true if proxy settings were provided and should be retried, false if cancelled
     */
    boolean askProxySettings(String errorMessage);
}
