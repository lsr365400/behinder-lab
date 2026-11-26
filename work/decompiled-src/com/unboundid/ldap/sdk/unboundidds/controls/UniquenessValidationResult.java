/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.controls;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;

public enum UniquenessValidationResult {
    VALIDATION_PASSED("validation-passed"),
    VALIDATION_FAILED("validation-failed"),
    VALIDATION_NOT_ATTEMPTED("validation-not-attempted");

    @NotNull
    private final String name;

    private UniquenessValidationResult(String name) {
        this.name = name;
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    @Nullable
    public static UniquenessValidationResult forName(@NotNull String name) {
        String n = StaticUtils.toLowerCase(name).replace('_', '-');
        for (UniquenessValidationResult r : UniquenessValidationResult.values()) {
            if (!r.getName().equals(n)) continue;
            return r;
        }
        return null;
    }

    @NotNull
    public String toString() {
        return this.name;
    }
}

