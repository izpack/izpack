package com.izforge.izpack.installer.web;

import com.izforge.izpack.api.data.Pack;

/**
 * Console-based implementation of {@link WebAccessorProgressHandler}.
 */
public class ConsoleWebAccessorProgressHandler implements WebAccessorProgressHandler
{
    @Override
    public void start(String url, int contentLength)
    {
        String sizeStr = (contentLength > 0) ? "(" + Pack.toByteUnitsString(contentLength) + ")" : "";
        System.out.println("Downloading " + url + " " + sizeStr);
    }

    @Override
    public void reportProgress(String status, int current)
    {
        // Simple console progress might be too noisy, but let's at least print something if status changes
        // For now, we can skip or do a simple dot printer
    }

    @Override
    public void finish()
    {
        System.out.println("Done.");
    }

    @Override
    public boolean isCancelled()
    {
        return false;
    }
}
