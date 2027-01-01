/*
 * IzPack - Copyright 2001-2008 Julien Ponge, All Rights Reserved.
 *
 * http://izpack.org/
 * http://izpack.codehaus.org/
 *
 * Copyright 2002 Johannes Lehtinen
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

import java.awt.Component;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.net.Authenticator;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.PasswordAuthentication;
import java.net.URL;
import java.net.URLConnection;

/**
 * Handles web access during installation, providing support for proxy configuration and password
 * authentication.
 *
 * @author Chadwick McHenry
 * @author <a href="vralev@redhat.com">Vladimir Ralev</a>
 * @version 1.0
 */
public class WebAccessor
{
    private final WebAccessorAuthenticator authenticator;
    private final WebAccessorProgressHandler progressHandler;
    private String url;
    private int contentLength = -1;

    /**
     * Create a WebAccessor that prompts for proxies and passwords using an appropriate mechanism
     * (GUI or Console) based on the environment.
     *
     * @param parent determines the frame in which the dialog is displayed; if null, console or
     *               no-op interaction is used.
     */
    public WebAccessor(Component parent)
    {
        this(createDefaultAuthenticator(parent), createDefaultProgressHandler(parent));
    }

    /**
     * Create a WebAccessor with specific handlers for authentication and progress.
     *
     * @param authenticator   the authenticator to use
     * @param progressHandler the progress handler to use
     */
    public WebAccessor(WebAccessorAuthenticator authenticator,
            WebAccessorProgressHandler progressHandler)
    {
        this.authenticator = authenticator;
        this.progressHandler = progressHandler;
        registerAuthenticator();
    }

    private void registerAuthenticator()
    {
        Authenticator.setDefault(new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication()
            {
                if (authenticator != null)
                {
                    return authenticator.getPasswordAuthentication(getRequestingPrompt(),
                            getRequestingSite());
                }
                return null;
            }
        });
    }

    /**
     * Opens a URL connection and returns its InputStream for the specified URL.
     *
     * @param url the url to open the stream to.
     * @return an input stream ready to read
     * @throws IOException if the stream cannot be opened
     */
    public InputStream openInputStream(URL url) throws IOException
    {
        this.url = url.toExternalForm();
        while (true)
        {
            try
            {
                URLConnection connection = url.openConnection();
                if (connection instanceof HttpURLConnection htc)
                {
                    contentLength = htc.getContentLength();
                }

                InputStream inputStream = connection.getInputStream();
                return new LoggedInputStream(inputStream, progressHandler, this.url, contentLength);
            }
            catch (ConnectException x)
            {
                if (authenticator != null
                        && authenticator.askProxySettings("Unable to connect: " + x.getMessage()))
                {
                    continue;
                }
                throw x;
            }
        }
    }

    private static WebAccessorAuthenticator createDefaultAuthenticator(Component parent)
    {
        if (useConsole(parent))
        {
            return new ConsoleWebAccessorAuthenticator();
        }
        if (useGui(parent))
        {
            return new GUIWebAccessorAuthenticator(parent);
        }
        return null;
    }

    private static WebAccessorProgressHandler createDefaultProgressHandler(Component parent)
    {
        if (useGui(parent))
        {
            return new GUIWebAccessorProgressHandler();
        }
        if (useConsole(parent))
        {
            return new ConsoleWebAccessorProgressHandler();
        }
        return null;
    }

    private static boolean useConsole(Component parent)
    {
        return parent == null && (System.console() != null
                || "true".equalsIgnoreCase(System.getProperty("izpack.console.force")));
    }

    private static boolean useGui(Component parent)
    {
        if (GraphicsEnvironment.isHeadless())
        {
            return false;
        }
        if (parent != null)
        {
            return true;
        }
        // If no parent, only use GUI if we are not in a CI environment
        return System.getenv("CI") == null && System.getenv("GITHUB_ACTIONS") == null;
    }

    public String getUrl()
    {
        return url;
    }

    public int getContentLength()
    {
        return contentLength;
    }
}
