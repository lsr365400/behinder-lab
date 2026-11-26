/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ExtendedRequest;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.extensions.ExtOpMessages;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class RevokeTOTPSharedSecretExtendedRequest
extends ExtendedRequest {
    @NotNull
    public static final String REVOKE_TOTP_SHARED_SECRET_REQUEST_OID = "1.3.6.1.4.1.30221.2.6.58";
    private static final byte TYPE_AUTHENTICATION_ID = -128;
    private static final byte TYPE_STATIC_PASSWORD = -127;
    private static final byte TYPE_TOTP_SHARED_SECRET = -126;
    private static final long serialVersionUID = 1437768898568182738L;
    @Nullable
    private final ASN1OctetString staticPassword;
    @Nullable
    private final String authenticationID;
    @Nullable
    private final String totpSharedSecret;

    public RevokeTOTPSharedSecretExtendedRequest(@Nullable String authenticationID, @Nullable String staticPassword, @Nullable String totpSharedSecret, @Nullable Control ... controls) {
        this(authenticationID, RevokeTOTPSharedSecretExtendedRequest.encodePassword(staticPassword), totpSharedSecret, controls);
    }

    public RevokeTOTPSharedSecretExtendedRequest(@Nullable String authenticationID, @Nullable byte[] staticPassword, @Nullable String totpSharedSecret, @Nullable Control ... controls) {
        this(authenticationID, RevokeTOTPSharedSecretExtendedRequest.encodePassword(staticPassword), totpSharedSecret, controls);
    }

    public RevokeTOTPSharedSecretExtendedRequest(@Nullable String authenticationID, @Nullable ASN1OctetString staticPassword, @Nullable String totpSharedSecret, @Nullable Control ... controls) {
        super(REVOKE_TOTP_SHARED_SECRET_REQUEST_OID, RevokeTOTPSharedSecretExtendedRequest.encodeValue(authenticationID, staticPassword, totpSharedSecret), controls);
        this.authenticationID = authenticationID;
        this.staticPassword = staticPassword;
        this.totpSharedSecret = totpSharedSecret;
    }

    public RevokeTOTPSharedSecretExtendedRequest(@NotNull ExtendedRequest request) throws LDAPException {
        super(request);
        ASN1OctetString value = request.getValue();
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_REVOKE_TOTP_SECRET_REQUEST_NO_VALUE.get());
        }
        try {
            String authID = null;
            ASN1OctetString staticPW = null;
            String totpSecret = null;
            block8: for (ASN1Element e : ASN1Sequence.decodeAsSequence(value.getValue()).elements()) {
                switch (e.getType()) {
                    case -128: {
                        authID = ASN1OctetString.decodeAsOctetString(e).stringValue();
                        continue block8;
                    }
                    case -127: {
                        staticPW = ASN1OctetString.decodeAsOctetString(e);
                        continue block8;
                    }
                    case -126: {
                        totpSecret = ASN1OctetString.decodeAsOctetString(e).stringValue();
                        continue block8;
                    }
                    default: {
                        throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_REVOKE_TOTP_SECRET_REQUEST_UNRECOGNIZED_TYPE.get(StaticUtils.toHex(e.getType())));
                    }
                }
            }
            if (authID == null && staticPW == null && totpSecret == null) {
                throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_REVOKE_TOTP_SECRET_REQUEST_NO_AUTHN_ID_OR_PW_OR_SECRET.get());
            }
            this.authenticationID = authID;
            this.staticPassword = staticPW;
            this.totpSharedSecret = totpSecret;
        } catch (LDAPException le) {
            Debug.debugException(le);
            throw le;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_REVOKE_TOTP_SECRET_REQUEST_ERROR_DECODING_VALUE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @Nullable
    private static ASN1OctetString encodePassword(@Nullable Object password) {
        if (password == null) {
            return null;
        }
        if (password instanceof byte[]) {
            return new ASN1OctetString(-127, (byte[])password);
        }
        return new ASN1OctetString(-127, String.valueOf(password));
    }

    @NotNull
    private static ASN1OctetString encodeValue(@Nullable String authenticationID, @Nullable ASN1OctetString staticPassword, @Nullable String totpSharedSecret) {
        if (totpSharedSecret == null) {
            Validator.ensureTrue(authenticationID != null || staticPassword != null, "If the TOTP shared secret is null, then at least one of the authentication ID and static password must be non-null.");
        }
        ArrayList<ASN1OctetString> elements = new ArrayList<ASN1OctetString>(3);
        if (authenticationID != null) {
            elements.add(new ASN1OctetString(-128, authenticationID));
        }
        if (staticPassword != null) {
            elements.add(staticPassword);
        }
        if (totpSharedSecret != null) {
            elements.add(new ASN1OctetString(-126, totpSharedSecret));
        }
        return new ASN1OctetString(new ASN1Sequence(elements).encode());
    }

    @Nullable
    public String getAuthenticationID() {
        return this.authenticationID;
    }

    @Nullable
    public String getStaticPasswordString() {
        if (this.staticPassword == null) {
            return null;
        }
        return this.staticPassword.stringValue();
    }

    @Nullable
    public byte[] getStaticPasswordBytes() {
        if (this.staticPassword == null) {
            return null;
        }
        return this.staticPassword.getValue();
    }

    @Nullable
    public String getTOTPSharedSecret() {
        return this.totpSharedSecret;
    }

    @Override
    @NotNull
    public RevokeTOTPSharedSecretExtendedRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public RevokeTOTPSharedSecretExtendedRequest duplicate(@Nullable Control[] controls) {
        RevokeTOTPSharedSecretExtendedRequest r = new RevokeTOTPSharedSecretExtendedRequest(this.authenticationID, this.staticPassword, this.totpSharedSecret, controls);
        r.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return r;
    }

    @Override
    @NotNull
    public String getExtendedRequestName() {
        return ExtOpMessages.INFO_REVOKE_TOTP_SECRET_REQUEST_NAME.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("RevokeTOTPSharedSecretExtendedRequest(");
        if (this.authenticationID != null) {
            buffer.append("authenticationID='");
            buffer.append(this.authenticationID);
            buffer.append("', ");
        }
        buffer.append("staticPasswordProvided=");
        buffer.append(this.staticPassword != null);
        buffer.append(", totpSharedSecretProvided=");
        buffer.append(this.totpSharedSecret != null);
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

