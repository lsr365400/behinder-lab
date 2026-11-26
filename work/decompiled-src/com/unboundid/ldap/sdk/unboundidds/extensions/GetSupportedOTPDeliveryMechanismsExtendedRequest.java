/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ExtendedRequest;
import com.unboundid.ldap.sdk.ExtendedResult;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.extensions.ExtOpMessages;
import com.unboundid.ldap.sdk.unboundidds.extensions.GetSupportedOTPDeliveryMechanismsExtendedResult;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class GetSupportedOTPDeliveryMechanismsExtendedRequest
extends ExtendedRequest {
    @NotNull
    public static final String GET_SUPPORTED_OTP_DELIVERY_MECHANISMS_REQUEST_OID = "1.3.6.1.4.1.30221.2.6.47";
    private static final byte TYPE_USER_DN = -128;
    private static final long serialVersionUID = -1670631089524097883L;
    @NotNull
    private final String userDN;

    public GetSupportedOTPDeliveryMechanismsExtendedRequest(@NotNull String userDN, @Nullable Control ... controls) {
        super(GET_SUPPORTED_OTP_DELIVERY_MECHANISMS_REQUEST_OID, GetSupportedOTPDeliveryMechanismsExtendedRequest.encodeValue(userDN), controls);
        this.userDN = userDN;
    }

    public GetSupportedOTPDeliveryMechanismsExtendedRequest(@NotNull ExtendedRequest request) throws LDAPException {
        super(request);
        ASN1OctetString value = request.getValue();
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_GET_SUPPORTED_OTP_MECH_REQUEST_NO_VALUE.get());
        }
        try {
            ASN1Element[] elements = ASN1Sequence.decodeAsSequence(value.getValue()).elements();
            this.userDN = ASN1OctetString.decodeAsOctetString(elements[0]).stringValue();
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_GET_SUPPORTED_OTP_MECH_REQUEST_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    private static ASN1OctetString encodeValue(@NotNull String userDN) {
        return new ASN1OctetString(new ASN1Sequence(new ASN1OctetString(-128, userDN)).encode());
    }

    @NotNull
    public String getUserDN() {
        return this.userDN;
    }

    @Override
    @NotNull
    public GetSupportedOTPDeliveryMechanismsExtendedResult process(@NotNull LDAPConnection connection, int depth) throws LDAPException {
        ExtendedResult extendedResponse = super.process(connection, depth);
        return new GetSupportedOTPDeliveryMechanismsExtendedResult(extendedResponse);
    }

    @Override
    @NotNull
    public GetSupportedOTPDeliveryMechanismsExtendedRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public GetSupportedOTPDeliveryMechanismsExtendedRequest duplicate(@Nullable Control[] controls) {
        GetSupportedOTPDeliveryMechanismsExtendedRequest r = new GetSupportedOTPDeliveryMechanismsExtendedRequest(this.userDN, controls);
        r.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return r;
    }

    @Override
    @NotNull
    public String getExtendedRequestName() {
        return ExtOpMessages.INFO_GET_SUPPORTED_OTP_MECH_REQ_NAME.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("GetSupportedOTPDeliveryMechanismsExtendedRequest(userDN='");
        buffer.append(this.userDN);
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

