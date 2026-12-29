package com.izforge.izpack.installer.web;

/**
 * Interface for reporting progress during web downloads.
 */
public interface WebAccessorProgressHandler
{
    /**
     * Called when a download starts.
     *
     * @param url           the URL being downloaded
     * @param contentLength the total length of the content, or -1 if unknown
     */
    void start(String url, int contentLength);

    /**
     * Called to report progress.
     *
     * @param status  the status message (e.g., download speed)
     * @param current the number of bytes downloaded so far
     */
    void reportProgress(String status, int current);

    /**
     * Called when the download finishes or is closed.
     */
    void finish();

    /**
     * Check if the download has been cancelled by the user.
     *
     * @return true if cancelled, false otherwise
     */
    boolean isCancelled();
}
