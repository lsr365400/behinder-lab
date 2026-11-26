/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.webkit.network;

import com.sun.webkit.network.about.Handler;
import java.net.MalformedURLException;
import java.net.NetPermission;
import java.net.URL;
import java.net.URLStreamHandler;
import java.security.AccessController;
import java.security.Permission;
import java.util.Map;

public final class URLs {
    private static final Map<String, URLStreamHandler> HANDLER_MAP = Map.of((Object)"about", (Object)new Handler(), (Object)"data", (Object)new com.sun.webkit.network.data.Handler());
    private static final Permission streamHandlerPermission = new NetPermission("specifyStreamHandler");

    private URLs() {
        throw new AssertionError();
    }

    public static URL newURL(String string) throws MalformedURLException {
        return URLs.newURL(null, string);
    }

    public static URL newURL(URL uRL, String string) throws MalformedURLException {
        try {
            return new URL(uRL, string);
        } catch (MalformedURLException malformedURLException) {
            URLStreamHandler uRLStreamHandler;
            int n = string.indexOf(58);
            URLStreamHandler uRLStreamHandler2 = uRLStreamHandler = n != -1 ? HANDLER_MAP.get(string.substring(0, n).toLowerCase()) : null;
            if (uRLStreamHandler == null) {
                throw malformedURLException;
            }
            try {
                URL uRL2 = AccessController.doPrivileged(() -> {
                    try {
                        return new URL(uRL, string, uRLStreamHandler);
                    } catch (MalformedURLException malformedURLException) {
                        throw new RuntimeException(malformedURLException);
                    }
                }, null, streamHandlerPermission);
                return uRL2;
            } catch (RuntimeException runtimeException) {
                if (runtimeException.getCause() instanceof MalformedURLException) {
                    throw (MalformedURLException)runtimeException.getCause();
                }
                throw runtimeException;
            }
        }
    }
}

