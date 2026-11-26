/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.experimental;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.CompareRequest;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.OperationType;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.experimental.DraftChuLDAPLogSchema00Entry;
import com.unboundid.ldap.sdk.experimental.ExperimentalMessages;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class DraftChuLDAPLogSchema00CompareEntry
extends DraftChuLDAPLogSchema00Entry {
    @NotNull
    public static final String ATTR_ENCODED_ASSERTION = "reqAssertion";
    private static final long serialVersionUID = 7968358177150902271L;
    @NotNull
    private final ASN1OctetString assertionValue;
    @NotNull
    private final String attributeName;

    public DraftChuLDAPLogSchema00CompareEntry(@NotNull Entry entry) throws LDAPException {
        super(entry, OperationType.COMPARE);
        byte[] avaBytes = entry.getAttributeValueBytes(ATTR_ENCODED_ASSERTION);
        if (avaBytes == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_LOGSCHEMA_DECODE_MISSING_REQUIRED_ATTR.get(entry.getDN(), ATTR_ENCODED_ASSERTION));
        }
        try {
            ASN1Element[] elements = ASN1Sequence.decodeAsSequence(avaBytes).elements();
            this.attributeName = ASN1OctetString.decodeAsOctetString(elements[0]).stringValue();
            this.assertionValue = ASN1OctetString.decodeAsOctetString(elements[1]);
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_LOGSCHEMA_DECODE_COMPARE_AVA_ERROR.get(entry.getDN(), ATTR_ENCODED_ASSERTION), e);
        }
    }

    @NotNull
    public String getAttributeName() {
        return this.attributeName;
    }

    @NotNull
    public String getAssertionValueString() {
        return this.assertionValue.stringValue();
    }

    @NotNull
    public byte[] getAssertionValueBytes() {
        return this.assertionValue.getValue();
    }

    @NotNull
    public CompareRequest toCompareRequest() {
        return new CompareRequest(this.getTargetEntryDN(), this.attributeName, this.assertionValue.getValue(), this.getRequestControlArray());
    }
}

