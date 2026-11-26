/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener.interceptor;

import com.unboundid.ldap.listener.LDAPListenerClientConnection;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedSASLBindRequest;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedSASLBindResult;
import com.unboundid.ldap.listener.interceptor.InterceptedOperation;
import com.unboundid.ldap.protocol.BindRequestProtocolOp;
import com.unboundid.ldap.sdk.BindResult;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.GenericSASLBindRequest;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
final class InterceptedSASLBindOperation
extends InterceptedOperation
implements InMemoryInterceptedSASLBindRequest,
InMemoryInterceptedSASLBindResult {
    @NotNull
    private BindResult bindResult;
    @Nullable
    private GenericSASLBindRequest bindRequest;

    InterceptedSASLBindOperation(@NotNull LDAPListenerClientConnection clientConnection, int messageID, @NotNull BindRequestProtocolOp requestOp, @Nullable Control ... requestControls) {
        super(clientConnection, messageID);
        this.bindRequest = (GenericSASLBindRequest)requestOp.toBindRequest(requestControls);
        this.bindResult = null;
    }

    @Override
    @NotNull
    public GenericSASLBindRequest getRequest() {
        return this.bindRequest;
    }

    @Override
    public void setRequest(@NotNull GenericSASLBindRequest bindRequest) {
        this.bindRequest = bindRequest;
    }

    @Override
    @Nullable
    public BindResult getResult() {
        return this.bindResult;
    }

    @Override
    public void setResult(@NotNull BindResult bindResult) {
        this.bindResult = bindResult;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("InterceptedSASLBindOperation(");
        this.appendCommonToString(buffer);
        buffer.append(", request=");
        buffer.append(this.bindRequest);
        buffer.append(", result=");
        buffer.append(this.bindResult);
        buffer.append(')');
    }
}

