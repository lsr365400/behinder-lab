/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.utils.custom;

import java.net.URLStreamHandler;
import java.net.URLStreamHandlerFactory;
import net.rebeyond.behinder.utils.custom.RestrictFileHandler;
import sun.net.www.protocol.https.Handler;

public class RestrictedURLStreamHandlerFactory
implements URLStreamHandlerFactory {
    @Override
    public URLStreamHandler createURLStreamHandler(String protocol) {
        if (protocol.equals("http")) {
            return null;
        }
        if (protocol.equals("https")) {
            return new Handler();
        }
        if (protocol.equals("file")) {
            return new RestrictFileHandler();
        }
        return null;
    }
}

