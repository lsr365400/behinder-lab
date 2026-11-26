/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.persist;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;

public enum FilterUsage {
    REQUIRED,
    ALWAYS_ALLOWED,
    CONDITIONALLY_ALLOWED,
    EXCLUDED;


    @Nullable
    public static FilterUsage forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "required": {
                return REQUIRED;
            }
            case "alwaysallowed": 
            case "always-allowed": 
            case "always_allowed": {
                return ALWAYS_ALLOWED;
            }
            case "conditionallyallowed": 
            case "conditionally-allowed": 
            case "conditionally_allowed": {
                return CONDITIONALLY_ALLOWED;
            }
            case "excluded": {
                return EXCLUDED;
            }
        }
        return null;
    }
}

