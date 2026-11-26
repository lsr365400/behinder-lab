/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public enum AlertSeverity {
    INFO("info"),
    WARNING("warning"),
    ERROR("error"),
    FATAL("fatal");

    @NotNull
    private final String name;

    private AlertSeverity(String name) {
        this.name = name;
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    @Nullable
    public static AlertSeverity forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "info": {
                return INFO;
            }
            case "warning": {
                return WARNING;
            }
            case "error": {
                return ERROR;
            }
            case "fatal": {
                return FATAL;
            }
        }
        return null;
    }

    @NotNull
    public String toString() {
        return this.name;
    }
}

