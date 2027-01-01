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

import com.izforge.izpack.api.data.Pack;

import javax.swing.*;

/**
 * GUI-based implementation of {@link WebAccessorProgressHandler}.
 */
public class GUIWebAccessorProgressHandler implements WebAccessorProgressHandler
{
    private DownloadPanel downloader;
    private volatile boolean cancelled = false;

    @Override
    public void start(final String url, final int contentLength)
    {
        if (!SwingUtilities.isEventDispatchThread())
        {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run()
                {
                    startInEDT(url, contentLength);
                }
            });
        }
        else
        {
            startInEDT(url, contentLength);
        }
    }

    private void startInEDT(String url, int contentLength)
    {
        String sizeStr = (contentLength > 0) ? "(" + Pack.toByteUnitsString(contentLength) + ")"
                : "";

        downloader = new DownloadPanel(this);
        downloader.setTitle("Downloading");
        downloader.setFileLabel(url + " " + sizeStr);
        downloader.setLocationRelativeTo(null);
        downloader.setVisible(true);
        if (contentLength > 0)
        {
            downloader.setProgressMax(contentLength);
            downloader.setProgressCurrent(0);
        }

        // Hook up cancellation
        // This is tricky because DownloadPanel currently calls lis.setCancelled(true)
    }

    @Override
    public void reportProgress(String status, int current)
    {
        if (downloader != null)
        {
            downloader.setStatusLabel(status);
            downloader.setProgressCurrent(current);
        }
    }

    @Override
    public void finish()
    {
        if (downloader != null)
        {
            if (!SwingUtilities.isEventDispatchThread())
            {
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run()
                    {
                        downloader.setVisible(false);
                        downloader.dispose();
                    }
                });
            }
            else
            {
                downloader.setVisible(false);
                downloader.dispose();
            }
        }
    }

    @Override
    public boolean isCancelled()
    {
        // To be connected to DownloadPanel
        return cancelled;
    }

    public void setCancelled(boolean cancelled)
    {
        this.cancelled = cancelled;
    }
}
