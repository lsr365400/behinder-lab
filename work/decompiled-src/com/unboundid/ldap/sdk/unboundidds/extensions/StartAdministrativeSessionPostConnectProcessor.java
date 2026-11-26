/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.ldap.sdk.ExtendedResult;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPExtendedOperationException;
import com.unboundid.ldap.sdk.PostConnectProcessor;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.extensions.StartAdministrativeSessionExtendedRequest;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class StartAdministrativeSessionPostConnectProcessor
implements PostConnectProcessor,
Serializable {
    private static final long serialVersionUID = 3327980552475726214L;
    @NotNull
    private final StartAdministrativeSessionExtendedRequest request;

    public StartAdministrativeSessionPostConnectProcessor(@NotNull StartAdministrativeSessionExtendedRequest request) {
        this.request = request;
    }

    @Override
    public void processPreAuthenticatedConnection(@NotNull LDAPConnection connection) throws LDAPException {
        ExtendedResult result = connection.processExtendedOperation(this.request.duplicate());
        if (result.getResultCode() != ResultCode.SUCCESS) {
            throw new LDAPExtendedOperationException(result);
        }
    }

    @Override
    public void processPostAuthenticatedConnection(@NotNull LDAPConnection connection) throws LDAPException {
    }
}

