/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.transformations;

import com.unboundid.ldap.sdk.Entry;
import com.unboundid.util.NotNull;

final class PreEncodedLDIFEntry
extends Entry {
    private static final long serialVersionUID = 6342345192453693575L;
    @NotNull
    private final byte[] ldifBytes;

    PreEncodedLDIFEntry(@NotNull Entry entry, @NotNull byte[] ldifBytes) {
        super(entry);
        this.ldifBytes = ldifBytes;
    }

    @NotNull
    byte[] getLDIFBytes() {
        return this.ldifBytes;
    }
}

