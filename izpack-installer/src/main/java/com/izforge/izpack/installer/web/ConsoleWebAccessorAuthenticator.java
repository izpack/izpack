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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.PasswordAuthentication;

/**
 * Console-based implementation of {@link WebAccessorAuthenticator}.
 */
public class ConsoleWebAccessorAuthenticator implements WebAccessorAuthenticator
{
    @Override
    public PasswordAuthentication getPasswordAuthentication(String prompt, InetAddress addr)
    {
        System.out.println("Enter Password");
        if (addr != null)
        {
            prompt += " (" + addr.getHostName() + ")";
        }
        System.out.println(prompt);
        try
        {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            System.out.print("Name: ");
            String name = reader.readLine();
            if (name == null)
            {
                return null;
            }
            System.out.print("Password: ");
            String password = reader.readLine();
            if (password == null)
            {
                return null;
            }
            return new PasswordAuthentication(name, password.toCharArray());
        }
        catch (IOException e)
        {
            return null;
        }
    }

    @Override
    public boolean askProxySettings(String errorMessage)
    {
        System.out.println("Proxy Configuration");
        if (errorMessage != null && !errorMessage.isEmpty())
        {
            System.out.println(errorMessage);
        }
        try
        {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            String hostDefaultValue = System.getProperty("proxyHost", "");
            String portDefaultValue = System.getProperty("proxyPort", "");

            System.out.print("Host [" + hostDefaultValue + "]: ");
            String host = reader.readLine();
            if (host == null)
            {
                return false;
            }
            if (host.isEmpty())
            {
                host = hostDefaultValue;
            }

            System.out.print("Port [" + portDefaultValue + "]: ");
            String port = reader.readLine();
            if (port == null)
            {
                return false;
            }
            if (port.isEmpty())
            {
                port = portDefaultValue;
            }

            if (!host.isEmpty() && !port.isEmpty())
            {
                System.setProperty("proxySet", "true");
                System.setProperty("proxyHost", host);
                System.setProperty("proxyPort", port);
                return true;
            }
        }
        catch (IOException e)
        {
            return false;
        }
        return false;
    }
}
