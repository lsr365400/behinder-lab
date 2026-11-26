/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;

public enum MultiUpdateChangesApplied {
    NONE(0),
    ALL(1),
    PARTIAL(2);

    private final int intValue;

    private MultiUpdateChangesApplied(int intValue) {
        this.intValue = intValue;
    }

    public int intValue() {
        return this.intValue;
    }

    @Nullable
    public static MultiUpdateChangesApplied valueOf(int intValue) {
        for (MultiUpdateChangesApplied v : MultiUpdateChangesApplied.values()) {
            if (intValue != v.intValue) continue;
            return v;
        }
        return null;
    }

    @Nullable
    public static MultiUpdateChangesApplied forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "none": {
                return NONE;
            }
            case "all": {
                return ALL;
            }
            case "partial": {
                return PARTIAL;
            }
        }
        return null;
    }
}

