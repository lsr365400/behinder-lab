/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.json;

import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import com.unboundid.util.json.JSONBoolean;
import com.unboundid.util.json.JSONNumber;
import com.unboundid.util.json.JSONString;
import com.unboundid.util.json.JSONValue;
import java.io.Serializable;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class JSONField
implements Serializable {
    private static final long serialVersionUID = -1397826405959590851L;
    @NotNull
    private final JSONValue value;
    @NotNull
    private final String name;

    public JSONField(@NotNull String name, @NotNull JSONValue value) {
        Validator.ensureNotNull(name);
        Validator.ensureNotNull(value);
        this.name = name;
        this.value = value;
    }

    public JSONField(@NotNull String name, boolean value) {
        this(name, value ? JSONBoolean.TRUE : JSONBoolean.FALSE);
    }

    public JSONField(@NotNull String name, long value) {
        this(name, new JSONNumber(value));
    }

    public JSONField(@NotNull String name, double value) {
        this(name, new JSONNumber(value));
    }

    public JSONField(@NotNull String name, @NotNull String value) {
        this(name, new JSONString(value));
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    @NotNull
    public JSONValue getValue() {
        return this.value;
    }

    public int hashCode() {
        return this.name.hashCode() + this.value.hashCode();
    }

    public boolean equals(@Nullable Object o) {
        if (o == this) {
            return true;
        }
        if (o instanceof JSONField) {
            JSONField f = (JSONField)o;
            return this.name.equals(f.name) && this.value.equals(f.value);
        }
        return false;
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        JSONString.encodeString(this.name, buffer);
        buffer.append(':');
        this.value.toString(buffer);
    }
}

