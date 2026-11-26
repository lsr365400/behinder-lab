/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.tools;

import com.unboundid.ldap.sdk.Entry;
import com.unboundid.util.NotNull;
import java.util.Set;

final class SplitLDIFEntry
extends Entry {
    @NotNull
    static final String SET_NAME_OUTSIDE_SPLIT = ".outside-split";
    @NotNull
    static final String SET_NAME_ERRORS = ".errors";
    private static final long serialVersionUID = 3082656046595242989L;
    @NotNull
    private final byte[] ldifBytes;
    @NotNull
    private final Set<String> sets;

    SplitLDIFEntry(@NotNull Entry e, @NotNull byte[] ldifBytes, @NotNull Set<String> sets) {
        super(e);
        this.ldifBytes = ldifBytes;
        this.sets = sets;
    }

    @NotNull
    byte[] getLDIFBytes() {
        return this.ldifBytes;
    }

    @NotNull
    Set<String> getSets() {
        return this.sets;
    }
}

