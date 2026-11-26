/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.json;

import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.json.JSONBuffer;
import java.io.Serializable;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_THREADSAFE)
public abstract class JSONValue
implements Serializable {
    private static final long serialVersionUID = -4446120225858980451L;

    public abstract int hashCode();

    public abstract boolean equals(@Nullable Object var1);

    public abstract boolean equals(@NotNull JSONValue var1, boolean var2, boolean var3, boolean var4);

    @NotNull
    public abstract String toString();

    public abstract void toString(@NotNull StringBuilder var1);

    @NotNull
    public abstract String toSingleLineString();

    public abstract void toSingleLineString(@NotNull StringBuilder var1);

    @NotNull
    public abstract String toNormalizedString();

    public abstract void toNormalizedString(@NotNull StringBuilder var1);

    @NotNull
    public abstract String toNormalizedString(boolean var1, boolean var2, boolean var3);

    public abstract void toNormalizedString(@NotNull StringBuilder var1, boolean var2, boolean var3, boolean var4);

    public abstract void appendToJSONBuffer(@NotNull JSONBuffer var1);

    public abstract void appendToJSONBuffer(@NotNull String var1, @NotNull JSONBuffer var2);
}

