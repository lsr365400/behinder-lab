/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public enum GSSAPIChannelBindingType {
    NONE("none"),
    TLS_SERVER_END_POINT("tls-server-end-point");

    @NotNull
    private final String name;

    private GSSAPIChannelBindingType(String name) {
        this.name = name;
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    @Nullable
    public static GSSAPIChannelBindingType forName(@NotNull String name) {
        String convertedName = StaticUtils.toLowerCase(name).replace('_', '-');
        for (GSSAPIChannelBindingType t2 : GSSAPIChannelBindingType.values()) {
            if (!t2.name.equals(convertedName)) continue;
            return t2;
        }
        return null;
    }
}

