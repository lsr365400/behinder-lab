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
import java.util.Comparator;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ReverseComparator<T>
implements Comparator<T>,
Serializable {
    private static final long serialVersionUID = -4615537960027681276L;
    @Nullable
    private final Comparator<T> baseComparator;

    public ReverseComparator() {
        this.baseComparator = null;
    }

    public ReverseComparator(@NotNull Comparator<T> baseComparator) {
        this.baseComparator = baseComparator;
    }

    @Override
    public int compare(@NotNull T o1, @NotNull T o2) {
        int baseValue = this.baseComparator == null ? ((Comparable)o1).compareTo(o2) : this.baseComparator.compare(o1, o2);
        if (baseValue < 0) {
            return 1;
        }
        if (baseValue > 0) {
            return -1;
        }
        return 0;
    }

    public int hashCode() {
        if (this.baseComparator == null) {
            return 0;
        }
        return this.baseComparator.hashCode();
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (o == null) {
            return false;
        }
        if (o == this) {
            return true;
        }
        if (!o.getClass().equals(ReverseComparator.class)) {
            return false;
        }
        ReverseComparator c = (ReverseComparator)o;
        if (this.baseComparator == null) {
            return c.baseComparator == null;
        }
        return this.baseComparator.equals(c.baseComparator);
    }
}

