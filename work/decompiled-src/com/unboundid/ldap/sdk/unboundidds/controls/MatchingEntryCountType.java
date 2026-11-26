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
public enum MatchingEntryCountType {
    EXAMINED_COUNT(-128),
    UNEXAMINED_COUNT(-127),
    UPPER_BOUND(-126),
    UNKNOWN(-125);

    private final byte berType;

    private MatchingEntryCountType(byte berType) {
        this.berType = berType;
    }

    public byte getBERType() {
        return this.berType;
    }

    public boolean isMoreSpecificThan(@NotNull MatchingEntryCountType t2) {
        switch (this) {
            case EXAMINED_COUNT: {
                return t2 != EXAMINED_COUNT;
            }
            case UNEXAMINED_COUNT: {
                return t2 != EXAMINED_COUNT && t2 != UNEXAMINED_COUNT;
            }
            case UPPER_BOUND: {
                return t2 != EXAMINED_COUNT && t2 != UNEXAMINED_COUNT && t2 != UPPER_BOUND;
            }
        }
        return false;
    }

    public boolean isLessSpecificThan(@NotNull MatchingEntryCountType t2) {
        switch (this) {
            case UNKNOWN: {
                return t2 != UNKNOWN;
            }
            case UPPER_BOUND: {
                return t2 != UNKNOWN && t2 != UPPER_BOUND;
            }
            case UNEXAMINED_COUNT: {
                return t2 != UNKNOWN && t2 != UPPER_BOUND && t2 != UNEXAMINED_COUNT;
            }
        }
        return false;
    }

    @Nullable
    public static MatchingEntryCountType valueOf(byte berType) {
        for (MatchingEntryCountType t2 : MatchingEntryCountType.values()) {
            if (t2.berType != berType) continue;
            return t2;
        }
        return null;
    }

    @Nullable
    public static MatchingEntryCountType forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "examinedcount": 
            case "examined-count": 
            case "examined_count": {
                return EXAMINED_COUNT;
            }
            case "unexaminedcount": 
            case "unexamined-count": 
            case "unexamined_count": {
                return UNEXAMINED_COUNT;
            }
            case "upperbound": 
            case "upper-bound": 
            case "upper_bound": {
                return UPPER_BOUND;
            }
            case "unknown": {
                return UNKNOWN;
            }
        }
        return null;
    }
}

