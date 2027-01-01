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
