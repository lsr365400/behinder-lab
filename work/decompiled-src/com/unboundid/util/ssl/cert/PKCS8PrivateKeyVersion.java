/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.ssl.cert;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public enum PKCS8PrivateKeyVersion {
    V1(0, "v1"),
    V2(1, "v2");

    private final int intValue;
    @NotNull
    private final String name;

    private PKCS8PrivateKeyVersion(int intValue, String name) {
        this.intValue = intValue;
        this.name = name;
    }

    int getIntValue() {
        return this.intValue;
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    @Nullable
    static PKCS8PrivateKeyVersion valueOf(int intValue) {
        for (PKCS8PrivateKeyVersion v : PKCS8PrivateKeyVersion.values()) {
            if (v.intValue != intValue) continue;
            return v;
        }
        return null;
    }

    @Nullable
    public static PKCS8PrivateKeyVersion forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "1": 
            case "v1": {
                return V1;
            }
            case "2": 
            case "v2": {
                return V2;
            }
        }
        return null;
    }
}

