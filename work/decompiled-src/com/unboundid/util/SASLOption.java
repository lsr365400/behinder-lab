/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class SASLOption
implements Serializable {
    private static final long serialVersionUID = -683675804002105357L;
    private final boolean isMultiValued;
    private final boolean isRequired;
    @NotNull
    private final String description;
    @NotNull
    private final String name;

    public SASLOption(@NotNull String name, @NotNull String description, boolean isRequired, boolean isMultiValued) {
        this.name = name;
        this.description = description;
        this.isRequired = isRequired;
        this.isMultiValued = isMultiValued;
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    @NotNull
    public String getDescription() {
        return this.description;
    }

    public boolean isRequired() {
        return this.isRequired;
    }

    public boolean isMultiValued() {
        return this.isMultiValued;
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("SASLOption(name='");
        buffer.append(this.name);
        buffer.append("', description='");
        buffer.append(this.description);
        buffer.append("', isRequired=");
        buffer.append(this.isRequired);
        buffer.append(", isMultiValued=");
        buffer.append(this.isMultiValued);
        buffer.append(')');
    }
}

