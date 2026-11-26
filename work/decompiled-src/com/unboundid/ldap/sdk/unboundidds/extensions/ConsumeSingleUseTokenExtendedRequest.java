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

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ConsumeSingleUseTokenExtendedRequest
extends ExtendedRequest {
    @NotNull
    public static final String CONSUME_SINGLE_USE_TOKEN_REQUEST_OID = "1.3.6.1.4.1.30221.2.6.51";
    private static final long serialVersionUID = -3162206445662323272L;
    @NotNull
    private final String tokenID;
    @NotNull
    private final String tokenValue;
    @NotNull
    private final String userDN;

    public ConsumeSingleUseTokenExtendedRequest(@NotNull String userDN, @NotNull String tokenID, @NotNull String tokenValue, @Nullable Control ... controls) {
        super(CONSUME_SINGLE_USE_TOKEN_REQUEST_OID, ConsumeSingleUseTokenExtendedRequest.encodeValue(userDN, tokenID, tokenValue), controls);
        this.userDN = userDN;
        this.tokenID = tokenID;
        this.tokenValue = tokenValue;
    }

    public ConsumeSingleUseTokenExtendedRequest(@NotNull ExtendedRequest request) throws LDAPException {
        super(request);
        ASN1OctetString value = request.getValue();
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_CONSUME_SINGLE_USE_TOKEN_REQUEST_NO_VALUE.get());
        }
        try {
            ASN1Element[] elements = ASN1Sequence.decodeAsSequence(value.getValue()).elements();
            this.userDN = ASN1OctetString.decodeAsOctetString(elements[0]).stringValue();
            this.tokenID = ASN1OctetString.decodeAsOctetString(elements[1]).stringValue();
            this.tokenValue = ASN1OctetString.decodeAsOctetString(elements[2]).stringValue();
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_CONSUME_SINGLE_USE_TOKEN_REQUEST_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    private static ASN1OctetString encodeValue(@NotNull String userDN, @NotNull String tokenID, @NotNull String tokenValue) {
        Validator.ensureNotNull(userDN);
        Validator.ensureNotNull(tokenID);
        Validator.ensureNotNull(tokenValue);
        ASN1Sequence valueSequence = new ASN1Sequence(new ASN1OctetString(userDN), new ASN1OctetString(tokenID), new ASN1OctetString(tokenValue));
        return new ASN1OctetString(valueSequence.encode());
    }

    @NotNull
    public String getUserDN() {
        return this.userDN;
    }

    @NotNull
    public String getTokenID() {
        return this.tokenID;
    }

    @NotNull
    public String getTokenValue() {
        return this.tokenValue;
    }

    @Override
    @NotNull
    public ConsumeSingleUseTokenExtendedRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public ConsumeSingleUseTokenExtendedRequest duplicate(@Nullable Control[] controls) {
        ConsumeSingleUseTokenExtendedRequest r = new ConsumeSingleUseTokenExtendedRequest(this.userDN, this.tokenID, this.tokenValue, controls);
        r.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return r;
    }

    @Override
    @NotNull
    public String getExtendedRequestName() {
        return ExtOpMessages.INFO_EXTENDED_REQUEST_NAME_CONSUME_SINGLE_USE_TOKEN.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("ConsumeSingleUseTokenExtendedRequest(userDN='");
        buffer.append(this.userDN);
        buffer.append("', tokenID='");
        buffer.append(this.tokenID);
        buffer.append('\'');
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

