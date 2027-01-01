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

/**
 * Console-based implementation of {@link WebAccessorProgressHandler}.
 */
public class ConsoleWebAccessorProgressHandler implements WebAccessorProgressHandler
{
    @Override
    public void start(String url, int contentLength)
    {
        String sizeStr = (contentLength > 0) ? "(" + Pack.toByteUnitsString(contentLength) + ")"
                : "";
        System.out.println("Downloading " + url + " " + sizeStr);
    }

    @Override
    public void reportProgress(String status, int current)
    {
        // Simple console progress might be too noisy, but let's at least print something if status
        // changes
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
