/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.webkit.perf;

import com.sun.javafx.logging.PlatformLogger;
import com.sun.webkit.perf.PerfLogger;
import com.sun.webkit.security.WCMessageDigest;
import java.nio.ByteBuffer;

public class WCMessageDigestPerfLogger
extends WCMessageDigest {
    private static final PlatformLogger log = PlatformLogger.getLogger(WCMessageDigestPerfLogger.class.getName());
    private static final PerfLogger logger = PerfLogger.getLogger(log);
    private final WCMessageDigest digest;

    public WCMessageDigestPerfLogger(WCMessageDigest wCMessageDigest) {
        this.digest = wCMessageDigest;
    }

    public static synchronized boolean isEnabled() {
        return logger.isEnabled();
    }

    @Override
    public void addBytes(ByteBuffer byteBuffer) {
        logger.resumeCount("ADDBYTES");
        this.digest.addBytes(byteBuffer);
        logger.suspendCount("ADDBYTES");
    }

    @Override
    public byte[] computeHash() {
        logger.resumeCount("COMPUTEHASH");
        byte[] byArray = this.digest.computeHash();
        logger.suspendCount("COMPUTEHASH");
        return byArray;
    }
}

