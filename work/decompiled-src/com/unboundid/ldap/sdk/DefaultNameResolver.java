/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.NameResolver;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class DefaultNameResolver
extends NameResolver {
    @NotNull
    private static final DefaultNameResolver INSTANCE = new DefaultNameResolver();

    private DefaultNameResolver() {
    }

    @NotNull
    public static DefaultNameResolver getInstance() {
        return INSTANCE;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("DefaultNameResolver()");
    }
}

