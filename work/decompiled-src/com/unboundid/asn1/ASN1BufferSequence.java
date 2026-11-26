/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.asn1;

import com.unboundid.asn1.ASN1Buffer;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class ASN1BufferSequence
implements Serializable {
    private static final long serialVersionUID = 7219098399193345629L;
    @NotNull
    private final ASN1Buffer buffer;
    private final int valueStartPos;

    ASN1BufferSequence(@NotNull ASN1Buffer buffer) {
        this.buffer = buffer;
        this.valueStartPos = buffer.length();
    }

    public void end() {
        this.buffer.endSequenceOrSet(this.valueStartPos);
    }
}

