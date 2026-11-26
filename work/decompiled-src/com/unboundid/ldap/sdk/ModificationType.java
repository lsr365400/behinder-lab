/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;
import java.util.HashMap;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ModificationType
implements Serializable {
    public static final int ADD_INT_VALUE = 0;
    @NotNull
    public static final ModificationType ADD = new ModificationType("ADD", 0);
    public static final int DELETE_INT_VALUE = 1;
    @NotNull
    public static final ModificationType DELETE = new ModificationType("DELETE", 1);
    public static final int REPLACE_INT_VALUE = 2;
    @NotNull
    public static final ModificationType REPLACE = new ModificationType("REPLACE", 2);
    public static final int INCREMENT_INT_VALUE = 3;
    @NotNull
    public static final ModificationType INCREMENT = new ModificationType("INCREMENT", 3);
    @NotNull
    private static final HashMap<Integer, ModificationType> UNDEFINED_MOD_TYPES = new HashMap(StaticUtils.computeMapCapacity(10));
    private static final long serialVersionUID = -7863114394728980308L;
    private final int intValue;
    @NotNull
    private final String name;

    private ModificationType(int intValue) {
        this.intValue = intValue;
        this.name = String.valueOf(intValue);
    }

    private ModificationType(@NotNull String name, int intValue) {
        this.name = name;
        this.intValue = intValue;
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    public int intValue() {
        return this.intValue;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @NotNull
    public static ModificationType valueOf(int intValue) {
        switch (intValue) {
            case 0: {
                return ADD;
            }
            case 1: {
                return DELETE;
            }
            case 2: {
                return REPLACE;
            }
            case 3: {
                return INCREMENT;
            }
        }
        HashMap<Integer, ModificationType> hashMap = UNDEFINED_MOD_TYPES;
        synchronized (hashMap) {
            ModificationType t2 = UNDEFINED_MOD_TYPES.get(intValue);
            if (t2 == null) {
                t2 = new ModificationType(intValue);
                UNDEFINED_MOD_TYPES.put(intValue, t2);
            }
            return t2;
        }
    }

    @Nullable
    public static ModificationType definedValueOf(int intValue) {
        switch (intValue) {
            case 0: {
                return ADD;
            }
            case 1: {
                return DELETE;
            }
            case 2: {
                return REPLACE;
            }
            case 3: {
                return INCREMENT;
            }
        }
        return null;
    }

    @NotNull
    public static ModificationType[] values() {
        return new ModificationType[]{ADD, DELETE, REPLACE, INCREMENT};
    }

    public int hashCode() {
        return this.intValue;
    }

    public boolean equals(@Nullable Object o) {
        if (o == null) {
            return false;
        }
        if (o == this) {
            return true;
        }
        if (o instanceof ModificationType) {
            return this.intValue == ((ModificationType)o).intValue;
        }
        return false;
    }

    @NotNull
    public String toString() {
        return this.name;
    }
}

