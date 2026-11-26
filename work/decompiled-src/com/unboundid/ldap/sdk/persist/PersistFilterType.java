/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.persist;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;

public enum PersistFilterType {
    PRESENCE,
    EQUALITY,
    STARTS_WITH,
    ENDS_WITH,
    CONTAINS,
    GREATER_OR_EQUAL,
    LESS_OR_EQUAL,
    APPROXIMATELY_EQUAL_TO;


    @Nullable
    public static PersistFilterType forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "presence": {
                return PRESENCE;
            }
            case "equality": {
                return EQUALITY;
            }
            case "startswith": 
            case "starts-with": 
            case "starts_with": {
                return STARTS_WITH;
            }
            case "endswith": 
            case "ends-with": 
            case "ends_with": {
                return ENDS_WITH;
            }
            case "contains": {
                return CONTAINS;
            }
            case "greaterorequal": 
            case "greater-or-equal": 
            case "greater_or_equal": {
                return GREATER_OR_EQUAL;
            }
            case "lessorequal": 
            case "less-or-equal": 
            case "less_or_equal": {
                return LESS_OR_EQUAL;
            }
            case "approximatelyequalto": 
            case "approximately-equal-to": 
            case "approximately_equal_to": {
                return APPROXIMATELY_EQUAL_TO;
            }
        }
        return null;
    }
}

