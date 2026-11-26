/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.asn1;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.util.ByteStringBuffer;
import com.unboundid.util.Debug;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ASN1Writer {
    @NotNull
    private static final ThreadLocal<ByteStringBuffer> BUFFERS = new ThreadLocal();
    private static final int MAX_BUFFER_LENGTH = 524288;

    private ASN1Writer() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void writeElement(@NotNull ASN1Element element, @NotNull OutputStream outputStream2) throws IOException {
        Debug.debugASN1Write(element);
        ByteStringBuffer buffer = BUFFERS.get();
        if (buffer == null) {
            buffer = new ByteStringBuffer();
            BUFFERS.set(buffer);
        }
        element.encodeTo(buffer);
        try {
            buffer.write(outputStream2);
        } finally {
            if (buffer.capacity() > 524288) {
                buffer.setCapacity(524288);
            }
            buffer.clear();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void writeElement(@NotNull ASN1Element element, @NotNull ByteBuffer buffer) throws BufferOverflowException {
        Debug.debugASN1Write(element);
        ByteStringBuffer b = BUFFERS.get();
        if (b == null) {
            b = new ByteStringBuffer();
            BUFFERS.set(b);
        }
        element.encodeTo(b);
        try {
            if (buffer.remaining() < b.length()) {
                throw new BufferOverflowException();
            }
            int pos = buffer.position();
            buffer.put(b.getBackingArray(), 0, b.length());
            buffer.limit(buffer.position());
            buffer.position(pos);
        } finally {
            if (b.capacity() > 524288) {
                b.setCapacity(524288);
            }
            b.clear();
        }
    }
}

