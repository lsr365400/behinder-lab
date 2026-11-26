/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.util;

import java.lang.reflect.Array;

public class ArrayUtils {
    private static int calculateNewLength(int n, int n2) {
        while (n < n2 + 1) {
            n *= 2;
        }
        return n;
    }

    public static <T> T[] ensureCapacity(T[] TArray, int n) {
        if (n < TArray.length) {
            return TArray;
        }
        int n2 = ArrayUtils.calculateNewLength(TArray.length, n);
        Object[] objectArray = (Object[])Array.newInstance(TArray.getClass().getComponentType(), n2);
        System.arraycopy(TArray, 0, objectArray, 0, TArray.length);
        return objectArray;
    }

    public static byte[] ensureCapacity(byte[] byArray, int n) {
        if (n < byArray.length) {
            return byArray;
        }
        int n2 = ArrayUtils.calculateNewLength(byArray.length, n);
        byte[] byArray2 = new byte[n2];
        System.arraycopy(byArray, 0, byArray2, 0, byArray.length);
        return byArray2;
    }

    public static char[] ensureCapacity(char[] cArray, int n) {
        if (n < cArray.length) {
            return cArray;
        }
        int n2 = ArrayUtils.calculateNewLength(cArray.length, n);
        char[] cArray2 = new char[n2];
        System.arraycopy(cArray, 0, cArray2, 0, cArray.length);
        return cArray2;
    }

    public static int[] ensureCapacity(int[] nArray, int n) {
        if (n < nArray.length) {
            return nArray;
        }
        int n2 = ArrayUtils.calculateNewLength(nArray.length, n);
        int[] nArray2 = new int[n2];
        System.arraycopy(nArray, 0, nArray2, 0, nArray.length);
        return nArray2;
    }
}

