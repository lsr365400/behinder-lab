/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.tasks;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public enum FailedDependencyAction {
    PROCESS("process"),
    CANCEL("cancel"),
    DISABLE("disable");

    @NotNull
    private final String name;

    private FailedDependencyAction(String name) {
        this.name = name;
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    @Nullable
    public static FailedDependencyAction forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "process": {
                return PROCESS;
            }
            case "cancel": {
                return CANCEL;
            }
            case "disable": {
                return DISABLE;
            }
        }
        return null;
    }

    @NotNull
    public String toString() {
        return this.name;
    }
}

