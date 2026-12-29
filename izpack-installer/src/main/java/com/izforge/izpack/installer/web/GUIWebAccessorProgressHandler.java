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
            SwingUtilities.invokeLater(new Runnable()
            {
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
        String sizeStr = (contentLength > 0) ? "(" + Pack.toByteUnitsString(contentLength) + ")" : "";
        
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
                SwingUtilities.invokeLater(new Runnable()
                {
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
