/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.controls;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.BindResult;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DecodeableControl;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.controls.ControlMessages;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class AuthorizationIdentityResponseControl
extends Control
implements DecodeableControl {
    @NotNull
    public static final String AUTHORIZATION_IDENTITY_RESPONSE_OID = "2.16.840.1.113730.3.4.15";
    private static final long serialVersionUID = -6315724175438820336L;
    @NotNull
    private final String authorizationID;

    AuthorizationIdentityResponseControl() {
        this.authorizationID = null;
    }

    public AuthorizationIdentityResponseControl(@NotNull String authorizationID) {
        super(AUTHORIZATION_IDENTITY_RESPONSE_OID, false, new ASN1OctetString(authorizationID));
        Validator.ensureNotNull(authorizationID);
        this.authorizationID = authorizationID;
    }

    public AuthorizationIdentityResponseControl(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) throws LDAPException {
        super(oid, isCritical, value);
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_AUTHZID_RESPONSE_NO_VALUE.get());
        }
        this.authorizationID = value.stringValue();
    }

    @Override
    @NotNull
    public AuthorizationIdentityResponseControl decodeControl(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) throws LDAPException {
        return new AuthorizationIdentityResponseControl(oid, isCritical, value);
    }

    @Nullable
    public static AuthorizationIdentityResponseControl get(@NotNull BindResult result) throws LDAPException {
        Control c = result.getResponseControl(AUTHORIZATION_IDENTITY_RESPONSE_OID);
        if (c == null) {
            return null;
        }
        if (c instanceof AuthorizationIdentityResponseControl) {
            return (AuthorizationIdentityResponseControl)c;
        }
        return new AuthorizationIdentityResponseControl(c.getOID(), c.isCritical(), c.getValue());
    }

    @NotNull
    public String getAuthorizationID() {
        return this.authorizationID;
    }

    @Override
    @NotNull
    public String getControlName() {
        return ControlMessages.INFO_CONTROL_NAME_AUTHZID_RESPONSE.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("AuthorizationIdentityResponseControl(authorizationID='");
        buffer.append(this.authorizationID);
        buffer.append("', isCritical=");
        buffer.append(this.isCritical());
        buffer.append(')');
    }
}

