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
public enum PKCS10CertificateSigningRequestVersion {
    V1(0, "v1");

    private final int intValue;
    @NotNull
    private final String name;

    private PKCS10CertificateSigningRequestVersion(int intValue, String name) {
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
    static PKCS10CertificateSigningRequestVersion valueOf(int intValue) {
        for (PKCS10CertificateSigningRequestVersion v : PKCS10CertificateSigningRequestVersion.values()) {
            if (v.intValue != intValue) continue;
            return v;
        }
        return null;
    }

    @Nullable
    public static PKCS10CertificateSigningRequestVersion forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "1": 
            case "v1": {
                return V1;
            }
        }
        return null;
    }
}

