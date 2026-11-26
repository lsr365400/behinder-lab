/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.core;

import net.rebeyond.behinder.entity.TransProtocol;

public interface ICrypt {
    public byte[] encrypt(byte[] var1) throws Exception;

    public byte[] decrypt(byte[] var1) throws Exception;

    public boolean verify() throws Exception;

    public byte[] encryptCompatible(byte[] var1) throws Exception;

    public byte[] decryptCompatible(byte[] var1) throws Exception;

    public TransProtocol getTransProtocol(String var1);

    public byte[] getDecodeClsBytes() throws Exception;

    public boolean isCustomized();
}

