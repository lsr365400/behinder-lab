/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.webkit.network;

import java.nio.ByteBuffer;

interface ByteBufferAllocator {
    public ByteBuffer allocate() throws InterruptedException;

    public void release(ByteBuffer var1);
}

