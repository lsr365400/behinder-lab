/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.BindResult;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.InternalSDKHelper;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.SASLBindRequest;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public abstract class UnboundIDTOTPBindRequest
extends SASLBindRequest {
    @NotNull
    public static final String UNBOUNDID_TOTP_MECHANISM_NAME = "UNBOUNDID-TOTP";
    static final byte TYPE_AUTHENTICATION_ID = -128;
    static final byte TYPE_AUTHORIZATION_ID = -127;
    static final byte TYPE_TOTP_PASSWORD = -126;
    static final byte TYPE_STATIC_PASSWORD = -125;
    private static final long serialVersionUID = -8751931123826994145L;
    @Nullable
    private final ASN1OctetString staticPassword;
    private volatile int messageID = -1;
    @NotNull
    private final String authenticationID;
    @Nullable
    private final String authorizationID;

    protected UnboundIDTOTPBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @Nullable String staticPassword, @Nullable Control ... controls) {
        super(controls);
        Validator.ensureNotNull(authenticationID);
        this.authenticationID = authenticationID;
        this.authorizationID = authorizationID;
        this.staticPassword = staticPassword == null ? null : new ASN1OctetString(-125, staticPassword);
    }

    protected UnboundIDTOTPBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @Nullable byte[] staticPassword, @Nullable Control ... controls) {
        super(controls);
        Validator.ensureNotNull(authenticationID);
        this.authenticationID = authenticationID;
        this.authorizationID = authorizationID;
        this.staticPassword = staticPassword == null ? null : new ASN1OctetString(-125, staticPassword);
    }

    protected UnboundIDTOTPBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @Nullable ASN1OctetString staticPassword, @Nullable Control ... controls) {
        super(controls);
        Validator.ensureNotNull(authenticationID);
        if (staticPassword != null) {
            Validator.ensureTrue(staticPassword.getType() == -125);
        }
        this.authenticationID = authenticationID;
        this.authorizationID = authorizationID;
        this.staticPassword = staticPassword;
    }

    @NotNull
    public final String getAuthenticationID() {
        return this.authenticationID;
    }

    @Nullable
    public final String getAuthorizationID() {
        return this.authorizationID;
    }

    @Nullable
    public final ASN1OctetString getStaticPassword() {
        return this.staticPassword;
    }

    @Override
    @NotNull
    public final String getSASLMechanismName() {
        return UNBOUNDID_TOTP_MECHANISM_NAME;
    }

    @Override
    @NotNull
    protected final BindResult process(@NotNull LDAPConnection connection, int depth) throws LDAPException {
        this.messageID = InternalSDKHelper.nextMessageID(connection);
        return this.sendBindRequest(connection, "", this.getSASLCredentials(), this.getControls(), this.getResponseTimeoutMillis(connection));
    }

    @NotNull
    protected abstract ASN1OctetString getSASLCredentials() throws LDAPException;

    @NotNull
    public static ASN1OctetString encodeCredentials(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull String totpPassword, @Nullable ASN1OctetString staticPassword) {
        Validator.ensureNotNull(authenticationID);
        Validator.ensureNotNull(totpPassword);
        ArrayList<ASN1OctetString> elements = new ArrayList<ASN1OctetString>(4);
        elements.add(new ASN1OctetString(-128, authenticationID));
        if (authorizationID != null) {
            elements.add(new ASN1OctetString(-127, authorizationID));
        }
        elements.add(new ASN1OctetString(-126, totpPassword));
        if (staticPassword != null) {
            if (staticPassword.getType() == -125) {
                elements.add(staticPassword);
            } else {
                elements.add(new ASN1OctetString(-125, staticPassword.getValue()));
            }
        }
        return new ASN1OctetString(new ASN1Sequence(elements).encode());
    }

    @Override
    public final int getLastMessageID() {
        return this.messageID;
    }

    @Override
    public final void toString(@NotNull StringBuilder buffer) {
        buffer.append("UnboundIDTOTPBindRequest(authID='");
        buffer.append(this.authenticationID);
        buffer.append("', ");
        if (this.authorizationID != null) {
            buffer.append("authzID='");
            buffer.append(this.authorizationID);
            buffer.append("', ");
        }
        buffer.append("includesStaticPassword=");
        buffer.append(this.staticPassword != null);
        Control[] controls = this.getControls();
        if (controls.length > 0) {
            buffer.append(", controls={");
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

