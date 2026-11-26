/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener.interceptor;

import com.unboundid.ldap.listener.LDAPListenerClientConnection;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedCompareRequest;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedCompareResult;
import com.unboundid.ldap.listener.interceptor.InterceptedOperation;
import com.unboundid.ldap.protocol.CompareRequestProtocolOp;
import com.unboundid.ldap.sdk.CompareRequest;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.ReadOnlyCompareRequest;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
final class InterceptedCompareOperation
extends InterceptedOperation
implements InMemoryInterceptedCompareRequest,
InMemoryInterceptedCompareResult {
    @NotNull
    private CompareRequest compareRequest;
    @Nullable
    private LDAPResult compareResult;

    InterceptedCompareOperation(@NotNull LDAPListenerClientConnection clientConnection, int messageID, @NotNull CompareRequestProtocolOp requestOp, @Nullable Control ... requestControls) {
        super(clientConnection, messageID);
        this.compareRequest = requestOp.toCompareRequest(requestControls);
        this.compareResult = null;
    }

    @Override
    @NotNull
    public ReadOnlyCompareRequest getRequest() {
        return this.compareRequest;
    }

    @Override
    public void setRequest(@NotNull CompareRequest compareRequest) {
        this.compareRequest = compareRequest;
    }

    @Override
    @Nullable
    public LDAPResult getResult() {
        return this.compareResult;
    }

    @Override
    public void setResult(@NotNull LDAPResult compareResult) {
        this.compareResult = compareResult;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("InterceptedCompareOperation(");
        this.appendCommonToString(buffer);
        buffer.append(", request=");
        buffer.append(this.compareRequest);
        buffer.append(", result=");
        buffer.append(this.compareResult);
        buffer.append(')');
    }
}

