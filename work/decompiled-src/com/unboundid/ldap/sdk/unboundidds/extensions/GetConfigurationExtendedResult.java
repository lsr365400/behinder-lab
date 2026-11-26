/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Enumerated;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ExtendedResult;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.extensions.ExtOpMessages;
import com.unboundid.ldap.sdk.unboundidds.extensions.GetConfigurationType;
import com.unboundid.util.Debug;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class GetConfigurationExtendedResult
extends ExtendedResult {
    @NotNull
    public static final String GET_CONFIG_RESULT_OID = "1.3.6.1.4.1.30221.2.6.29";
    private static final byte TYPE_CONFIG_TYPE = -128;
    private static final byte TYPE_FILE_NAME = -127;
    private static final byte TYPE_FILE_DATA = -126;
    private static final long serialVersionUID = 6042324433827773678L;
    @Nullable
    private final byte[] fileData;
    @Nullable
    private final GetConfigurationType configurationType;
    @Nullable
    private final String fileName;

    public GetConfigurationExtendedResult(@NotNull ExtendedResult result) throws LDAPException {
        super(result);
        ASN1OctetString value = result.getValue();
        if (value == null) {
            this.configurationType = null;
            this.fileName = null;
            this.fileData = null;
            return;
        }
        try {
            ASN1Element[] elements = ASN1Sequence.decodeAsSequence(value.getValue()).elements();
            int configType = ASN1Enumerated.decodeAsEnumerated(elements[0]).intValue();
            this.configurationType = GetConfigurationType.forIntValue(configType);
            if (this.configurationType == null) {
                throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_GET_CONFIG_RESULT_INVALID_CONFIG_TYPE.get(configType));
            }
            this.fileName = ASN1OctetString.decodeAsOctetString(elements[1]).stringValue();
            this.fileData = ASN1OctetString.decodeAsOctetString(elements[2]).getValue();
        } catch (LDAPException le) {
            Debug.debugException(le);
            throw le;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_GET_CONFIG_RESULT_ERROR_PARSING_VALUE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    public GetConfigurationExtendedResult(int messageID, @NotNull ResultCode resultCode, @Nullable String diagnosticMessage, @Nullable String matchedDN, @Nullable String[] referralURLs, @Nullable GetConfigurationType configurationType, @Nullable String fileName, @Nullable byte[] fileData, @Nullable Control ... responseControls) {
        super(messageID, resultCode, diagnosticMessage, matchedDN, referralURLs, configurationType == null ? null : GET_CONFIG_RESULT_OID, GetConfigurationExtendedResult.encodeValue(configurationType, fileName, fileData), responseControls);
        this.configurationType = configurationType;
        this.fileName = fileName;
        this.fileData = fileData;
    }

    @Nullable
    public static ASN1OctetString encodeValue(@Nullable GetConfigurationType configurationType, @Nullable String fileName, @Nullable byte[] fileData) {
        if (configurationType == null) {
            Validator.ensureTrue(fileName == null, "The configuration file name must be null if the configuration type is null.");
            Validator.ensureTrue(fileData == null, "The configuration file data must be null if the configuration type is null.");
            return null;
        }
        Validator.ensureTrue(fileName != null, "The configuration file name must not be null if the configuration type is not null.");
        Validator.ensureTrue(fileData != null, "The configuration file data must not be null if the configuration type is not null.");
        ASN1Sequence valueSequence = new ASN1Sequence(new ASN1Enumerated(-128, configurationType.getIntValue()), new ASN1OctetString(-127, fileName), new ASN1OctetString(-126, fileData));
        return new ASN1OctetString(valueSequence.encode());
    }

    @Nullable
    public GetConfigurationType getConfigurationType() {
        return this.configurationType;
    }

    @Nullable
    public String getFileName() {
        return this.fileName;
    }

    @Nullable
    public byte[] getFileData() {
        return this.fileData;
    }

    @Nullable
    public InputStream getFileDataInputStream() {
        if (this.fileData == null) {
            return null;
        }
        return new ByteArrayInputStream(this.fileData);
    }

    @Override
    @NotNull
    public String getExtendedResultName() {
        return ExtOpMessages.INFO_EXTENDED_RESULT_NAME_GET_CONFIG.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        Control[] responseControls;
        String[] referralURLs;
        String matchedDN;
        String diagnosticMessage;
        buffer.append("GetConfigurationExtendedResult(resultCode=");
        buffer.append(this.getResultCode());
        int messageID = this.getMessageID();
        if (messageID >= 0) {
            buffer.append(", messageID=");
            buffer.append(messageID);
        }
        if (this.configurationType != null) {
            buffer.append(", configType=");
            buffer.append(this.configurationType.name());
        }
        if (this.fileName != null) {
            buffer.append(", fileName='");
            buffer.append(this.fileName);
            buffer.append('\'');
        }
        if (this.fileData != null) {
            buffer.append(", fileLength=");
            buffer.append(this.fileData.length);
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

