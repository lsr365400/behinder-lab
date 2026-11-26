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
import com.unboundid.ldap.sdk.unboundidds.extensions.IdentifyBackupCompatibilityProblemsExtendedResult;
import com.unboundid.util.Debug;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class IdentifyBackupCompatibilityProblemsExtendedRequest
extends ExtendedRequest {
    @NotNull
    public static final String IDENTIFY_BACKUP_COMPATIBILITY_PROBLEMS_REQUEST_OID = "1.3.6.1.4.1.30221.2.6.32";
    private static final byte TYPE_SOURCE_DESCRIPTOR = -128;
    private static final byte TYPE_TARGET_DESCRIPTOR = -127;
    private static final long serialVersionUID = 6723590129573376599L;
    @NotNull
    private final ASN1OctetString sourceDescriptor;
    @NotNull
    private final ASN1OctetString targetDescriptor;

    public IdentifyBackupCompatibilityProblemsExtendedRequest(@NotNull ASN1OctetString sourceDescriptor, @NotNull ASN1OctetString targetDescriptor, @Nullable Control ... controls) {
        super(IDENTIFY_BACKUP_COMPATIBILITY_PROBLEMS_REQUEST_OID, IdentifyBackupCompatibilityProblemsExtendedRequest.encodeValue(sourceDescriptor, targetDescriptor), controls);
        this.sourceDescriptor = new ASN1OctetString(-128, sourceDescriptor.getValue());
        this.targetDescriptor = new ASN1OctetString(-127, targetDescriptor.getValue());
    }

    public IdentifyBackupCompatibilityProblemsExtendedRequest(@NotNull ExtendedRequest r) throws LDAPException {
        super(r);
        ASN1OctetString value = r.getValue();
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_IDENTIFY_BACKUP_COMPAT_PROBLEMS_REQUEST_NO_VALUE.get());
        }
        try {
            ASN1Element[] elements = ASN1Sequence.decodeAsSequence(value.getValue()).elements();
            this.sourceDescriptor = new ASN1OctetString(-128, elements[0].getValue());
            this.targetDescriptor = new ASN1OctetString(-128, elements[1].getValue());
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_IDENTIFY_BACKUP_COMPAT_PROBLEMS_REQUEST_ERROR_PARSING_VALUE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    private static ASN1OctetString encodeValue(@NotNull ASN1OctetString sourceDescriptor, @NotNull ASN1OctetString targetDescriptor) {
        Validator.ensureNotNull(sourceDescriptor);
        Validator.ensureNotNull(targetDescriptor);
        ASN1Sequence valueSequence = new ASN1Sequence(new ASN1OctetString(-128, sourceDescriptor.getValue()), new ASN1OctetString(-127, targetDescriptor.getValue()));
        return new ASN1OctetString(valueSequence.encode());
    }

    @NotNull
    public ASN1OctetString getSourceDescriptor() {
        return this.sourceDescriptor;
    }

    @NotNull
    public ASN1OctetString getTargetDescriptor() {
        return this.targetDescriptor;
    }

    @Override
    @NotNull
    public IdentifyBackupCompatibilityProblemsExtendedResult process(@NotNull LDAPConnection connection, int depth) throws LDAPException {
        ExtendedResult extendedResponse = super.process(connection, depth);
        return new IdentifyBackupCompatibilityProblemsExtendedResult(extendedResponse);
    }

    @Override
    @NotNull
    public IdentifyBackupCompatibilityProblemsExtendedRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public IdentifyBackupCompatibilityProblemsExtendedRequest duplicate(@Nullable Control[] controls) {
        IdentifyBackupCompatibilityProblemsExtendedRequest r = new IdentifyBackupCompatibilityProblemsExtendedRequest(this.sourceDescriptor, this.targetDescriptor, controls);
        r.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return r;
    }

    @Override
    @NotNull
    public String getExtendedRequestName() {
        return ExtOpMessages.INFO_EXTENDED_REQUEST_NAME_IDENTIFY_BACKUP_COMPAT_PROBLEMS.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("IdentifyBackupCompatibilityProblemsExtendedRequest(sourceDescriptorLength=");
        buffer.append(this.sourceDescriptor.getValueLength());
        buffer.append(", targetDescriptorLength=");
        buffer.append(this.targetDescriptor.getValueLength());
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

