/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.AsyncRequestID;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.OperationType;
import com.unboundid.ldap.sdk.ResponseAcceptor;
import com.unboundid.util.NotNull;

interface CommonAsyncHelper
extends ResponseAcceptor {
    @NotNull
    public AsyncRequestID getAsyncRequestID();

    @NotNull
    public LDAPConnection getConnection();

    public long getCreateTimeNanos();

    @NotNull
    public OperationType getOperationType();
}

