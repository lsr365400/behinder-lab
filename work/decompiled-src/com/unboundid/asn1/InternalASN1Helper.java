/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.asn1;

import com.unboundid.asn1.ASN1StreamReader;
import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import javax.security.sasl.SaslClient;

@InternalUseOnly
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class InternalASN1Helper {
    private InternalASN1Helper() {
    }

    @InternalUseOnly
    public static void setSASLClient(@NotNull ASN1StreamReader asn1StreamReader, @NotNull SaslClient saslClient) {
        asn1StreamReader.setSASLClient(saslClient);
    }
}

