/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.utils.custom;

import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import sun.net.www.protocol.file.Handler;

public class RestrictFileHandler
extends Handler {
    @Override
    public synchronized URLConnection openConnection(URL url) throws IOException {
        return super.openConnection(url);
    }
}

