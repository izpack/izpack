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
