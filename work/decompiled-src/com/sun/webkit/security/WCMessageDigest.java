/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.webkit.security;

import com.sun.javafx.webkit.WCMessageDigestImpl;
import com.sun.webkit.perf.WCMessageDigestPerfLogger;
import java.nio.ByteBuffer;

public abstract class WCMessageDigest {
    protected static WCMessageDigest getInstance(String string) {
        try {
            WCMessageDigestImpl wCMessageDigestImpl = new WCMessageDigestImpl(string);
            return WCMessageDigestPerfLogger.isEnabled() ? new WCMessageDigestPerfLogger(wCMessageDigestImpl) : wCMessageDigestImpl;
        } catch (Exception exception) {
            return null;
        }
    }

    public abstract void addBytes(ByteBuffer var1);

    public abstract byte[] computeHash();
}

