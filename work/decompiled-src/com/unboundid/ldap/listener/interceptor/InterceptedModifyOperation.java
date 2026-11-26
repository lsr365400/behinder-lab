/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener.interceptor;

import com.unboundid.ldap.listener.LDAPListenerClientConnection;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedModifyRequest;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedModifyResult;
import com.unboundid.ldap.listener.interceptor.InterceptedOperation;
import com.unboundid.ldap.protocol.ModifyRequestProtocolOp;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.ModifyRequest;
import com.unboundid.ldap.sdk.ReadOnlyModifyRequest;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
final class InterceptedModifyOperation
extends InterceptedOperation
implements InMemoryInterceptedModifyRequest,
InMemoryInterceptedModifyResult {
    @NotNull
    private ModifyRequest modifyRequest;
    @Nullable
    private LDAPResult modifyResult;

    InterceptedModifyOperation(@NotNull LDAPListenerClientConnection clientConnection, int messageID, @NotNull ModifyRequestProtocolOp requestOp, @Nullable Control ... requestControls) {
        super(clientConnection, messageID);
        this.modifyRequest = requestOp.toModifyRequest(requestControls);
        this.modifyResult = null;
    }

    @Override
    @NotNull
    public ReadOnlyModifyRequest getRequest() {
        return this.modifyRequest;
    }

    @Override
    public void setRequest(@NotNull ModifyRequest modifyRequest) {
        this.modifyRequest = modifyRequest;
    }

    @Override
    @Nullable
    public LDAPResult getResult() {
        return this.modifyResult;
    }

    @Override
    public void setResult(@NotNull LDAPResult modifyResult) {
        this.modifyResult = modifyResult;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("InterceptedModifyOperation(");
        this.appendCommonToString(buffer);
        buffer.append(", request=");
        buffer.append(this.modifyRequest);
        buffer.append(", result=");
        buffer.append(this.modifyResult);
        buffer.append(')');
    }
}

