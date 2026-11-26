/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldif;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public enum DuplicateValueBehavior {
    STRIP,
    RETAIN,
    REJECT;


    @Nullable
    public static DuplicateValueBehavior forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "strip": {
                return STRIP;
            }
            case "retain": {
                return RETAIN;
            }
            case "reject": {
                return REJECT;
            }
        }
        return null;
    }
}

