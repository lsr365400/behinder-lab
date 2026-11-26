/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener.interceptor;

import com.unboundid.ldap.listener.LDAPListenerClientConnection;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedExtendedRequest;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedExtendedResult;
import com.unboundid.ldap.listener.interceptor.InterceptedOperation;
import com.unboundid.ldap.protocol.ExtendedRequestProtocolOp;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ExtendedRequest;
import com.unboundid.ldap.sdk.ExtendedResult;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
final class InterceptedExtendedOperation
extends InterceptedOperation
implements InMemoryInterceptedExtendedRequest,
InMemoryInterceptedExtendedResult {
    @NotNull
    private ExtendedRequest extendedRequest;
    @Nullable
    private ExtendedResult extendedResult;

    InterceptedExtendedOperation(@NotNull LDAPListenerClientConnection clientConnection, int messageID, @NotNull ExtendedRequestProtocolOp requestOp, @Nullable Control ... requestControls) {
        super(clientConnection, messageID);
        this.extendedRequest = requestOp.toExtendedRequest(requestControls);
        this.extendedResult = null;
    }

    @Override
    @NotNull
    public ExtendedRequest getRequest() {
        return this.extendedRequest;
    }

    @Override
    public void setRequest(@NotNull ExtendedRequest extendedRequest) {
        this.extendedRequest = extendedRequest;
    }

    @Override
    @Nullable
    public ExtendedResult getResult() {
        return this.extendedResult;
    }

    @Override
    public void setResult(@NotNull ExtendedResult extendedResult) {
        this.extendedResult = extendedResult;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("InterceptedExtendedOperation(");
        this.appendCommonToString(buffer);
        buffer.append(", request=");
        buffer.append(this.extendedRequest);
        buffer.append(", result=");
        buffer.append(this.extendedResult);
        buffer.append(')');
    }
}

