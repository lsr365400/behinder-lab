/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1Integer;
import com.unboundid.ldap.sdk.BindResult;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPRequest;
import com.unboundid.ldap.sdk.OperationType;
import com.unboundid.util.Extensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@Extensible
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public abstract class BindRequest
extends LDAPRequest {
    @NotNull
    protected static final ASN1Integer VERSION_ELEMENT = new ASN1Integer(3);
    private static final long serialVersionUID = -1509925217235385907L;

    protected BindRequest(@Nullable Control[] controls) {
        super(controls);
    }

    @Override
    @NotNull
    protected abstract BindResult process(@NotNull LDAPConnection var1, int var2) throws LDAPException;

    @Override
    @NotNull
    public final OperationType getOperationType() {
        return OperationType.BIND;
    }

    @NotNull
    public abstract String getBindType();

    @Override
    @NotNull
    public abstract BindRequest duplicate();

    @Override
    @NotNull
    public abstract BindRequest duplicate(@Nullable Control[] var1);

    @Nullable
    public BindRequest getRebindRequest(@NotNull String host, int port) {
        return null;
    }
}

