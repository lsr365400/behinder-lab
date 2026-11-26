/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.controls;

import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.controls.ControlMessages;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class AuthorizationIdentityRequestControl
extends Control {
    @NotNull
    public static final String AUTHORIZATION_IDENTITY_REQUEST_OID = "2.16.840.1.113730.3.4.16";
    private static final long serialVersionUID = -4059607155175828138L;

    public AuthorizationIdentityRequestControl() {
        super(AUTHORIZATION_IDENTITY_REQUEST_OID, false, null);
    }

    public AuthorizationIdentityRequestControl(boolean isCritical) {
        super(AUTHORIZATION_IDENTITY_REQUEST_OID, isCritical, null);
    }

    public AuthorizationIdentityRequestControl(@NotNull Control control) throws LDAPException {
        super(control);
        if (control.hasValue()) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_AUTHZID_REQUEST_HAS_VALUE.get());
        }
    }

    @Override
    @NotNull
    public String getControlName() {
        return ControlMessages.INFO_CONTROL_NAME_AUTHZID_REQUEST.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("AuthorizationIdentityRequestControl(isCritical=");
        buffer.append(this.isCritical());
        buffer.append(')');
    }
}

