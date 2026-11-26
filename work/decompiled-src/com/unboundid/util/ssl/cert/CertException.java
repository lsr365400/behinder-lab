/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.ssl.cert;

import com.unboundid.util.LDAPSDKException;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class CertException
extends LDAPSDKException {
    private static final long serialVersionUID = -4999182955315408793L;

    public CertException(@NotNull String message) {
        super(message);
    }

    public CertException(@NotNull String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}

