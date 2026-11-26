/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.pisces;

public interface Surface {
    public int getWidth();

    public int getHeight();

    public void getRGB(int[] var1, int var2, int var3, int var4, int var5, int var6, int var7);

    public void setRGB(int[] var1, int var2, int var3, int var4, int var5, int var6, int var7);
}

