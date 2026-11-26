/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.asn1;

import com.unboundid.util.LDAPSDKException;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ASN1Exception
extends LDAPSDKException {
    private static final long serialVersionUID = 3234714599495723483L;

    public ASN1Exception(@NotNull String message) {
        super(message);
    }

    public ASN1Exception(@NotNull String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}

