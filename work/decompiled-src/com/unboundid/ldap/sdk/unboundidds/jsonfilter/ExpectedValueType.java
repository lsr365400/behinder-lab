/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.jsonfilter;

import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public enum ExpectedValueType {
    BOOLEAN("boolean"),
    EMPTY_ARRAY("empty-array"),
    NON_EMPTY_ARRAY("non-empty-array"),
    NULL("null"),
    NUMBER("number"),
    OBJECT("object"),
    STRING("string");

    @NotNull
    private final String name;

    private ExpectedValueType(String name) {
        this.name = name;
    }

    @Nullable
    public static ExpectedValueType forName(@NotNull String name) {
        switch (StaticUtils.toLowerCase(name)) {
            case "boolean": {
                return BOOLEAN;
            }
            case "emptyarray": 
            case "empty-array": 
            case "empty_array": {
                return EMPTY_ARRAY;
            }
            case "nonemptyarray": 
            case "non-empty-array": 
            case "non_empty_array": {
                return NON_EMPTY_ARRAY;
            }
            case "null": {
                return NULL;
            }
            case "number": {
                return NUMBER;
            }
            case "object": {
                return OBJECT;
            }
            case "string": {
                return STRING;
            }
        }
        return null;
    }

    @NotNull
    public String toString() {
        return this.name;
    }
}

