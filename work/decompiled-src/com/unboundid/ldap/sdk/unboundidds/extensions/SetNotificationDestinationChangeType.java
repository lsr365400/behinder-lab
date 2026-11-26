/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;

public enum SetNotificationDestinationChangeType {
    REPLACE(0),
    ADD(1),
    DELETE(2);

    private final int intValue;

    private SetNotificationDestinationChangeType(int intValue) {
        this.intValue = intValue;
    }

    public int intValue() {
        return this.intValue;
    }

    @Nullable
    public static SetNotificationDestinationChangeType valueOf(int intValue) {
        for (SetNotificationDestinationChangeType t2 : SetNotificationDestinationChangeType.values()) {
            if (t2.intValue != intValue) continue;
            return t2;
        }
        return null;
    }

    @Nullable
    public static SetNotificationDestinationChangeType forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "replace": {
                return REPLACE;
            }
            case "add": {
                return ADD;
            }
            case "delete": {
                return DELETE;
            }
        }
        return null;
    }
}

