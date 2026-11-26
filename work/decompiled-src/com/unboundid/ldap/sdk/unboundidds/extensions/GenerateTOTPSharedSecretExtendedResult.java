/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ExtendedResult;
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
public final class GenerateTOTPSharedSecretExtendedResult
extends ExtendedResult {
    @NotNull
    public static final String GENERATE_TOTP_SHARED_SECRET_RESULT_OID = "1.3.6.1.4.1.30221.2.6.57";
    private static final byte TYPE_TOTP_SHARED_SECRET = -128;
    private static final long serialVersionUID = 8505040895542971346L;
    @Nullable
    private final String totpSharedSecret;

    public GenerateTOTPSharedSecretExtendedResult(int messageID, @NotNull String totpSharedSecret, @Nullable Control ... responseControls) {
        this(messageID, ResultCode.SUCCESS, null, null, null, totpSharedSecret, responseControls);
    }

    public GenerateTOTPSharedSecretExtendedResult(int messageID, @NotNull ResultCode resultCode, @Nullable String diagnosticMessage, @Nullable String matchedDN, @Nullable String[] referralURLs, @Nullable String totpSharedSecret, @Nullable Control ... responseControls) {
        super(messageID, resultCode, diagnosticMessage, matchedDN, referralURLs, totpSharedSecret == null ? null : GENERATE_TOTP_SHARED_SECRET_RESULT_OID, GenerateTOTPSharedSecretExtendedResult.encodeValue(totpSharedSecret), responseControls);
        this.totpSharedSecret = totpSharedSecret;
        if (totpSharedSecret == null) {
            Validator.ensureTrue(resultCode != ResultCode.SUCCESS, "If the result code is SUCCESS, the TOTP shared secret must be non-null");
        }
    }

    public GenerateTOTPSharedSecretExtendedResult(@NotNull ExtendedResult extendedResult) throws LDAPException {
        super(extendedResult);
        ASN1OctetString value = extendedResult.getValue();
        if (value == null) {
            this.totpSharedSecret = null;
        } else {
            try {
                ASN1Element[] elements = ASN1Sequence.decodeAsSequence(value.getValue()).elements();
                this.totpSharedSecret = ASN1OctetString.decodeAsOctetString(elements[0]).stringValue();
            } catch (Exception e) {
                Debug.debugException(e);
                throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_GEN_TOTP_SECRET_RESULT_ERROR_DECODING_VALUE.get(StaticUtils.getExceptionMessage(e)));
            }
        }
    }

    @Nullable
    private static ASN1OctetString encodeValue(@Nullable String totpSharedSecret) {
        if (totpSharedSecret == null) {
            return null;
        }
        return new ASN1OctetString(new ASN1Sequence(new ASN1OctetString(-128, totpSharedSecret)).encode());
    }

    @Nullable
    public String getTOTPSharedSecret() {
        return this.totpSharedSecret;
    }

    @Override
    @NotNull
    public String getExtendedResultName() {
        return ExtOpMessages.INFO_GEN_TOTP_SECRET_RESULT_NAME.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        Control[] responseControls;
        String[] referralURLs;
        String matchedDN;
        String diagnosticMessage;
        buffer.append("GenerateTOTPSharedSecretExtendedResult(resultCode=");
        buffer.append(this.getResultCode());
        int messageID = this.getMessageID();
        if (messageID >= 0) {
            buffer.append(", messageID=");
            buffer.append(messageID);
        }
        if ((diagnosticMessage = this.getDiagnosticMessage()) != null) {
            buffer.append(", diagnosticMessage='");
            buffer.append(diagnosticMessage);
            buffer.append('\'');
        }
        if ((matchedDN = this.getMatchedDN()) != null) {
            buffer.append(", matchedDN='");
            buffer.append(matchedDN);
            buffer.append('\'');
        }
        if ((referralURLs = this.getReferralURLs()).length > 0) {
            buffer.append(", referralURLs={");
            for (int i = 0; i < referralURLs.length; ++i) {
                if (i > 0) {
                    buffer.append(", ");
                }
                buffer.append('\'');
                buffer.append(referralURLs[i]);
                buffer.append('\'');
            }
            buffer.append('}');
        }
        if ((responseControls = this.getResponseControls()).length > 0) {
            buffer.append(", responseControls={");
            for (int i = 0; i < responseControls.length; ++i) {
                if (i > 0) {
                    buffer.append(", ");
                }
                buffer.append(responseControls[i]);
            }
            buffer.append('}');
        }
        buffer.append(')');
    }
}

