/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.util;

import com.sun.tools.javac.util.Assert;
import com.sun.tools.javac.util.Convert;
import com.sun.tools.javac.util.Name;
import com.sun.tools.javac.util.Names;
import java.lang.ref.WeakReference;

public class UnsharedNameTable
extends Name.Table {
    private HashEntry[] hashes = null;
    private int hashMask;
    public int index;

    public static Name.Table create(Names names) {
        return new UnsharedNameTable(names);
    }

    public UnsharedNameTable(Names names, int n) {
        super(names);
        this.hashMask = n - 1;
        this.hashes = new HashEntry[n];
    }

    public UnsharedNameTable(Names names) {
        this(names, 32768);
    }

    @Override
    public Name fromChars(char[] cArray, int n, int n2) {
        byte[] byArray = new byte[n2 * 3];
        int n3 = Convert.chars2utf(cArray, n, byArray, 0, n2);
        return this.fromUtf(byArray, 0, n3);
    }

    @Override
    public Name fromUtf(byte[] byArray, int n, int n2) {
        int n3 = UnsharedNameTable.hashValue(byArray, n, n2) & this.hashMask;
        HashEntry hashEntry = this.hashes[n3];
        NameImpl nameImpl = null;
        HashEntry hashEntry2 = null;
        HashEntry hashEntry3 = hashEntry;
        while (hashEntry != null && hashEntry != null) {
            nameImpl = (NameImpl)hashEntry.get();
            if (nameImpl == null) {
                if (hashEntry3 == hashEntry) {
                    this.hashes[n3] = hashEntry3 = hashEntry.next;
                } else {
                    Assert.checkNonNull(hashEntry2, "previousNonNullTableEntry cannot be null here.");
                    hashEntry2.next = hashEntry.next;
                }
            } else {
                if (nameImpl.getByteLength() == n2 && UnsharedNameTable.equals(nameImpl.bytes, 0, byArray, n, n2)) {
                    return nameImpl;
                }
                hashEntry2 = hashEntry;
            }
            hashEntry = hashEntry.next;
        }
        byte[] byArray2 = new byte[n2];
        System.arraycopy(byArray, n, byArray2, 0, n2);
        nameImpl = new NameImpl(this, byArray2, this.index++);
        HashEntry hashEntry4 = new HashEntry(nameImpl);
        if (hashEntry2 == null) {
            this.hashes[n3] = hashEntry4;
        } else {
            Assert.checkNull((Object)hashEntry2.next, "previousNonNullTableEntry.next must be null.");
            hashEntry2.next = hashEntry4;
        }
        return nameImpl;
    }

    @Override
    public void dispose() {
        this.hashes = null;
    }

    static class HashEntry
    extends WeakReference<NameImpl> {
        HashEntry next;

        HashEntry(NameImpl nameImpl) {
            super(nameImpl);
        }
    }

    static class NameImpl
    extends Name {
        final byte[] bytes;
        final int index;

        NameImpl(UnsharedNameTable unsharedNameTable, byte[] byArray, int n) {
            super(unsharedNameTable);
            this.bytes = byArray;
            this.index = n;
        }

        @Override
        public int getIndex() {
            return this.index;
        }

        @Override
        public int getByteLength() {
            return this.bytes.length;
        }

        @Override
        public byte getByteAt(int n) {
            return this.bytes[n];
        }

        @Override
        public byte[] getByteArray() {
            return this.bytes;
        }

        @Override
        public int getByteOffset() {
            return 0;
        }
    }
}

