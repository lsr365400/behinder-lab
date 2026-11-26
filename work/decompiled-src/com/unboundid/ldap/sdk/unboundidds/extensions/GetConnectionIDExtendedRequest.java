/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ExtendedRequest;
import com.unboundid.ldap.sdk.ExtendedResult;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.extensions.ExtOpMessages;
import com.unboundid.ldap.sdk.unboundidds.extensions.GetConnectionIDExtendedResult;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class GetConnectionIDExtendedRequest
extends ExtendedRequest {
    @NotNull
    public static final String GET_CONNECTION_ID_REQUEST_OID = "1.3.6.1.4.1.30221.1.6.2";
    private static final long serialVersionUID = 4787797927715098127L;

    public GetConnectionIDExtendedRequest() {
        this((Control[])null);
    }

    public GetConnectionIDExtendedRequest(@Nullable Control[] controls) {
        super(GET_CONNECTION_ID_REQUEST_OID, null, controls);
    }

    public GetConnectionIDExtendedRequest(@NotNull ExtendedRequest extendedRequest) throws LDAPException {
        super(extendedRequest);
        if (extendedRequest.hasValue()) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_GET_CONN_ID_REQUEST_HAS_VALUE.get());
        }
    }

    @Override
    @NotNull
    public GetConnectionIDExtendedResult process(@NotNull LDAPConnection connection, int depth) throws LDAPException {
        ExtendedResult extendedResponse = super.process(connection, depth);
        return new GetConnectionIDExtendedResult(extendedResponse);
    }

    @Override
    @NotNull
    public GetConnectionIDExtendedRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public GetConnectionIDExtendedRequest duplicate(@Nullable Control[] controls) {
        GetConnectionIDExtendedRequest r = new GetConnectionIDExtendedRequest(controls);
        r.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return r;
    }

    @Override
    @NotNull
    public String getExtendedRequestName() {
        return ExtOpMessages.INFO_EXTENDED_REQUEST_NAME_GET_CONNECTION_ID.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("GetConnectionIDExtendedRequest(");
        Control[] controls = this.getControls();
        if (controls.length > 0) {
            buffer.append("controls={");
            for (int i = 0; i < controls.length; ++i) {
                if (i > 0) {
                    buffer.append(", ");
                }
                buffer.append(controls[i]);
            }
            buffer.append('}');
        }
        buffer.append(')');
    }
}

