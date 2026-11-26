/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.logs;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public enum BindRequestAuthenticationType {
    INTERNAL,
    SASL,
    SIMPLE;


    @Nullable
    public static BindRequestAuthenticationType forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "internal": {
                return INTERNAL;
            }
            case "sasl": {
                return SASL;
            }
            case "simple": {
                return SIMPLE;
            }
        }
        return null;
    }
}

