/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.logs;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public enum AccessLogOperationType {
    ABANDON("ABANDON"),
    ADD("ADD"),
    BIND("BIND"),
    COMPARE("COMPARE"),
    DELETE("DELETE"),
    EXTENDED("EXTENDED"),
    MODIFY("MODIFY"),
    MODDN("MODDN"),
    SEARCH("SEARCH"),
    UNBIND("UNBIND");

    @NotNull
    private final String logIdentifier;

    private AccessLogOperationType(String logIdentifier) {
        this.logIdentifier = logIdentifier;
    }

    @NotNull
    public String getLogIdentifier() {
        return this.logIdentifier;
    }

    @Nullable
    public static AccessLogOperationType forName(@NotNull String logIdentifier) {
        for (AccessLogOperationType t2 : AccessLogOperationType.values()) {
            if (!t2.logIdentifier.equals(logIdentifier)) continue;
            return t2;
        }
        return null;
    }
}

