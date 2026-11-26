/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.json;

import com.unboundid.util.LDAPSDKException;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class JSONException
extends LDAPSDKException {
    private static final long serialVersionUID = -769276547486681889L;

    public JSONException(@NotNull String message) {
        super(message);
    }

    public JSONException(@NotNull String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}

