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
public final class JSONBoolean
extends JSONValue {
    @NotNull
    public static final JSONBoolean FALSE = new JSONBoolean(false);
    @NotNull
    public static final JSONBoolean TRUE = new JSONBoolean(true);
    private static final long serialVersionUID = -5090296701442873481L;
    private final boolean booleanValue;
    @NotNull
    private final String stringRepresentation;

    public JSONBoolean(boolean booleanValue) {
        this.booleanValue = booleanValue;
        this.stringRepresentation = booleanValue ? "true" : "false";
    }

    public boolean booleanValue() {
        return this.booleanValue;
    }

    @Override
    public int hashCode() {
        return this.booleanValue ? Boolean.TRUE.hashCode() : Boolean.FALSE.hashCode();
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (o == this) {
            return true;
        }
        if (o instanceof JSONBoolean) {
            JSONBoolean b = (JSONBoolean)o;
            return b.booleanValue == this.booleanValue;
        }
        return false;
    }

    @Override
    public boolean equals(@NotNull JSONValue v, boolean ignoreFieldNameCase, boolean ignoreValueCase, boolean ignoreArrayOrder) {
        return v instanceof JSONBoolean && this.booleanValue == ((JSONBoolean)v).booleanValue;
    }

    @Override
    @NotNull
    public String toString() {
        return this.stringRepresentation;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append(this.stringRepresentation);
    }

    @Override
    @NotNull
    public String toSingleLineString() {
        return this.stringRepresentation;
    }

    @Override
    public void toSingleLineString(@NotNull StringBuilder buffer) {
        buffer.append(this.stringRepresentation);
    }

    @Override
    @NotNull
    public String toNormalizedString() {
        return this.stringRepresentation;
    }

    @Override
    public void toNormalizedString(@NotNull StringBuilder buffer) {
        buffer.append(this.stringRepresentation);
    }

    @Override
    @NotNull
    public String toNormalizedString(boolean ignoreFieldNameCase, boolean ignoreValueCase, boolean ignoreArrayOrder) {
        return this.stringRepresentation;
    }

    @Override
    public void toNormalizedString(@NotNull StringBuilder buffer, boolean ignoreFieldNameCase, boolean ignoreValueCase, boolean ignoreArrayOrder) {
        buffer.append(this.stringRepresentation);
    }

    @Override
    public void appendToJSONBuffer(@NotNull JSONBuffer buffer) {
        buffer.appendBoolean(this.booleanValue);
    }

    @Override
    public void appendToJSONBuffer(@NotNull String fieldName, @NotNull JSONBuffer buffer) {
        buffer.appendBoolean(fieldName, this.booleanValue);
    }
}

