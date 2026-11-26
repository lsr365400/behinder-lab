/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ObjectPair<F, S>
implements Serializable {
    private static final long serialVersionUID = -8610279945233778440L;
    @Nullable
    private final F first;
    @Nullable
    private final S second;

    public ObjectPair(@Nullable F first, @Nullable S second) {
        this.first = first;
        this.second = second;
    }

    @Nullable
    public F getFirst() {
        return this.first;
    }

    @Nullable
    public S getSecond() {
        return this.second;
    }

    public int hashCode() {
        int h = 0;
        if (this.first != null) {
            h += this.first.hashCode();
        }
        if (this.second != null) {
            h += this.second.hashCode();
        }
        return h;
    }

    public boolean equals(@Nullable Object o) {
        if (o == null) {
            return false;
        }
        if (o == this) {
            return true;
        }
        if (o instanceof ObjectPair) {
            ObjectPair p = (ObjectPair)o;
            if (this.first == null ? p.first != null : !this.first.equals(p.first)) {
                return false;
            }
            return !(this.second == null ? p.second != null : !this.second.equals(p.second));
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
        buffer.append("ObjectPair(first=");
        buffer.append(String.valueOf(this.first));
        buffer.append(", second=");
        buffer.append(String.valueOf(this.second));
        buffer.append(')');
    }
}

