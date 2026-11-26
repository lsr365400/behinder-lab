/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.json;

import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.json.JSONBuffer;
import com.unboundid.util.json.JSONValue;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class JSONNull
extends JSONValue {
    @NotNull
    public static final JSONNull NULL = new JSONNull();
    private static final long serialVersionUID = -8359265286375144526L;

    @Override
    public int hashCode() {
        return 1;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        return o == this || o instanceof JSONNull;
    }

    @Override
    public boolean equals(@NotNull JSONValue v, boolean ignoreFieldNameCase, boolean ignoreValueCase, boolean ignoreArrayOrder) {
        return v instanceof JSONNull;
    }

    @Override
    @NotNull
    public String toString() {
        return "null";
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("null");
    }

    @Override
    @NotNull
    public String toSingleLineString() {
        return "null";
    }

    @Override
    public void toSingleLineString(@NotNull StringBuilder buffer) {
        buffer.append("null");
    }

    @Override
    @NotNull
    public String toNormalizedString() {
        return "null";
    }

    @Override
    public void toNormalizedString(@NotNull StringBuilder buffer) {
        buffer.append("null");
    }

    @Override
    @NotNull
    public String toNormalizedString(boolean ignoreFieldNameCase, boolean ignoreValueCase, boolean ignoreArrayOrder) {
        return "null";
    }

    @Override
    public void toNormalizedString(@NotNull StringBuilder buffer, boolean ignoreFieldNameCase, boolean ignoreValueCase, boolean ignoreArrayOrder) {
        buffer.append("null");
    }

    @Override
    public void appendToJSONBuffer(@NotNull JSONBuffer buffer) {
        buffer.appendNull();
    }

    @Override
    public void appendToJSONBuffer(@NotNull String fieldName, @NotNull JSONBuffer buffer) {
        buffer.appendNull(fieldName);
    }
}

