/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.controls;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public enum EntryRight {
    ADD("add"),
    DELETE("delete"),
    READ("read"),
    WRITE("write"),
    PROXY("proxy");

    @NotNull
    private final String name;

    private EntryRight(String name) {
        this.name = name;
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    @Nullable
    public static EntryRight forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "add": {
                return ADD;
            }
            case "delete": {
                return DELETE;
            }
            case "read": {
                return READ;
            }
            case "write": {
                return WRITE;
            }
            case "proxy": {
                return PROXY;
            }
        }
        return null;
    }

    @NotNull
    public String toString() {
        return this.name;
    }
}

