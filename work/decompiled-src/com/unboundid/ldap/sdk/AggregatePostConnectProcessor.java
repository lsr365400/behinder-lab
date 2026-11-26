/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.PostConnectProcessor;
import com.unboundid.util.NotNull;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class AggregatePostConnectProcessor
implements PostConnectProcessor {
    @NotNull
    private final List<PostConnectProcessor> processors;

    public AggregatePostConnectProcessor(@NotNull PostConnectProcessor ... processors) {
        this(StaticUtils.toList(processors));
    }

    public AggregatePostConnectProcessor(@NotNull Collection<? extends PostConnectProcessor> processors) {
        this.processors = processors == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<PostConnectProcessor>(processors));
    }

    @Override
    public void processPreAuthenticatedConnection(@NotNull LDAPConnection connection) throws LDAPException {
        for (PostConnectProcessor p : this.processors) {
            p.processPreAuthenticatedConnection(connection);
        }
    }

    @Override
    public void processPostAuthenticatedConnection(@NotNull LDAPConnection connection) throws LDAPException {
        for (PostConnectProcessor p : this.processors) {
            p.processPostAuthenticatedConnection(connection);
        }
    }
}

