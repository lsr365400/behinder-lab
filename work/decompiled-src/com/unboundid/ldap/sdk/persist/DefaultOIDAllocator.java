/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.persist;

import com.unboundid.ldap.sdk.persist.OIDAllocator;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class DefaultOIDAllocator
extends OIDAllocator {
    @NotNull
    private static final DefaultOIDAllocator INSTANCE = new DefaultOIDAllocator();
    private static final long serialVersionUID = 4815405566303309719L;

    private DefaultOIDAllocator() {
    }

    @NotNull
    public static DefaultOIDAllocator getInstance() {
        return INSTANCE;
    }

    @Override
    @NotNull
    public String allocateAttributeTypeOID(@NotNull String name) {
        return StaticUtils.toLowerCase(name) + "-oid";
    }

    @Override
    @NotNull
    public String allocateObjectClassOID(@NotNull String name) {
        return StaticUtils.toLowerCase(name) + "-oid";
    }
}

