/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener.interceptor;

import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedIntermediateResponse;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedRequest;
import com.unboundid.ldap.listener.interceptor.InterceptedOperation;
import com.unboundid.ldap.protocol.IntermediateResponseProtocolOp;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.IntermediateResponse;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
final class InterceptedIntermediateResponse
extends InterceptedOperation
implements InMemoryInterceptedIntermediateResponse {
    @NotNull
    private final InterceptedOperation op;
    @Nullable
    private IntermediateResponse response;

    InterceptedIntermediateResponse(@NotNull InterceptedOperation op, @NotNull IntermediateResponseProtocolOp response, @Nullable Control ... responseControls) {
        super(op);
        this.op = op;
        this.response = response.toIntermediateResponse(responseControls);
    }

    @Override
    @NotNull
    public InMemoryInterceptedRequest getRequest() {
        return this.op;
    }

    @Override
    @Nullable
    public IntermediateResponse getIntermediateResponse() {
        return this.response;
    }

    @Override
    public void setIntermediateResponse(@Nullable IntermediateResponse response) {
        this.response = response;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("InterceptedIntermediateResponse(");
        buffer.append("op=");
        buffer.append(this.op);
        buffer.append(", response=");
        buffer.append(this.response);
        buffer.append(')');
    }
}

