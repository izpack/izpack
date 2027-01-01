/*
 * IzPack - Copyright 2001-2008 Julien Ponge, All Rights Reserved.
 *
 * http://izpack.org/
 * http://izpack.codehaus.org/
 *
 * Copyright 2007 Vladimir Ralev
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
import org.apache.commons.io.input.CountingInputStream;

import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;

/**
 * Wraps an InputStream in order to track how much bytes are being read, and then updates the
 * progress dialog. When the stream is opened the progress dialog shows up. When the stream is
 * closed the dialog is disposed. Make sure you are closing the streams.
 *
 * @author <a href="vralev@redhat.com">Vladimir Ralev</a>
 * @version $Revision: 1.1 $
 */
public class LoggedInputStream extends InputStream
{
    private CountingInputStream is;
    private WebAccessorProgressHandler handler;
    private long lastTime = -1;
    private long lastBytes = -1;

    public LoggedInputStream(InputStream is, WebAccessorProgressHandler handler, String url,
            int contentLength)
    {
        if (is == null)
        {
            throw new RuntimeException("Unable to connect");
        }
        this.is = new CountingInputStream(is);
        this.handler = handler;

        if (handler != null)
        {
            handler.start(url, contentLength);
        }
    }

    public int available() throws IOException
    {
        return is.available();
    }

    public void close() throws IOException
    {
        if (handler != null)
        {
            handler.finish();
        }
        is.close();
    }

    public synchronized void mark(int readlimit)
    {
        is.mark(readlimit);
    }

    public boolean markSupported()
    {
        return is.markSupported();
    }

    public synchronized void reset() throws IOException
    {
        is.reset();
    }

    public long skip(long n) throws IOException
    {
        return is.skip(n);
    }

    public int read(byte[] b, int off, int len) throws IOException
    {
        int bytes = is.read(b, off, len);
        update();
        return bytes;
    }

    public int read(byte[] b) throws IOException
    {
        int bytes = is.read(b);
        update();
        return bytes;
    }

    public int read() throws IOException
    {
        int bytes = is.read();
        update();
        return bytes;
    }

    /**
     * Updates the download progress.
     *
     * @throws InterruptedIOException if the download has been cancelled
     */
    private void update() throws IOException
    {
        long bytesRead = is.getByteCount();

        if (lastTime > 0)
        {
            long currTime = System.currentTimeMillis();
            long diff = currTime - lastTime;
            if (diff > 800)
            {
                double bps = (double) (bytesRead - lastBytes) / ((double) (diff) / 1000.);
                if (handler != null)
                {
                    handler.reportProgress(Pack.toByteUnitsString(Math.round(bps)) + "/s",
                            (int) bytesRead);
                }
                lastTime = currTime;
                lastBytes = bytesRead;
            }
        }
        else
        {
            lastTime = System.currentTimeMillis();
            lastBytes = bytesRead;
        }
        if (handler != null)
        {
            handler.reportProgress(null, (int) bytesRead);
        }
        if (handler != null && handler.isCancelled())
        {
            throw new InterruptedIOException("Cancelled");
        }
    }
}