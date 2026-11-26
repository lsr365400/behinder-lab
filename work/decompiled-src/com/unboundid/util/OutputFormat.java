/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public enum OutputFormat {
    COLUMNS,
    TAB_DELIMITED_TEXT,
    CSV;


    @Nullable
    public static OutputFormat forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "columns": {
                return COLUMNS;
            }
            case "tabdelimitedtext": 
            case "tab-delimited-text": 
            case "tab_delimited_text": {
                return TAB_DELIMITED_TEXT;
            }
            case "csv": {
                return CSV;
            }
        }
        return null;
    }
}

