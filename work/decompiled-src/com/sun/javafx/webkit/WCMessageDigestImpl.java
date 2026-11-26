/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.webkit;

import com.sun.webkit.security.WCMessageDigest;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class WCMessageDigestImpl
extends WCMessageDigest {
    private final MessageDigest digest;

    public WCMessageDigestImpl(String string) throws NoSuchAlgorithmException {
        this.digest = MessageDigest.getInstance(string);
    }

    @Override
    public void addBytes(ByteBuffer byteBuffer) {
        this.digest.update(byteBuffer);
    }

    @Override
    public byte[] computeHash() {
        return this.digest.digest();
    }
}

