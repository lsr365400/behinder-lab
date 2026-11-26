/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.controls;

import com.unboundid.asn1.ASN1Boolean;
import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.controls.ControlMessages;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.io.Serializable;
import java.util.ArrayList;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class SortKey
implements Serializable {
    private static final byte TYPE_MATCHING_RULE_ID = -128;
    private static final byte TYPE_REVERSE_ORDER = -127;
    private static final long serialVersionUID = -8631224188301402858L;
    private final boolean reverseOrder;
    @NotNull
    private final String attributeName;
    @Nullable
    private final String matchingRuleID;

    public SortKey(@NotNull String attributeName) {
        this(attributeName, null, false);
    }

    public SortKey(@NotNull String attributeName, boolean reverseOrder) {
        this(attributeName, null, reverseOrder);
    }

    public SortKey(@NotNull String attributeName, @Nullable String matchingRuleID, boolean reverseOrder) {
        Validator.ensureNotNull(attributeName);
        this.attributeName = attributeName;
        this.matchingRuleID = matchingRuleID;
        this.reverseOrder = reverseOrder;
    }

    @NotNull
    public String getAttributeName() {
        return this.attributeName;
    }

    @Nullable
    public String getMatchingRuleID() {
        return this.matchingRuleID;
    }

    public boolean reverseOrder() {
        return this.reverseOrder;
    }

    @NotNull
    ASN1Sequence encode() {
        ArrayList<ASN1Element> elements = new ArrayList<ASN1Element>(3);
        elements.add(new ASN1OctetString(this.attributeName));
        if (this.matchingRuleID != null) {
            elements.add(new ASN1OctetString(-128, this.matchingRuleID));
        }
        if (this.reverseOrder) {
            elements.add(new ASN1Boolean(-127, this.reverseOrder));
        }
        return new ASN1Sequence(elements);
    }

    @NotNull
    public static SortKey decode(@NotNull ASN1Element element) throws LDAPException {
        ASN1Element[] elements;
        try {
            elements = ASN1Sequence.decodeAsSequence(element).elements();
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_SORT_KEY_NOT_SEQUENCE.get(e), e);
        }
        if (elements.length < 1 || elements.length > 3) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_SORT_KEY_INVALID_ELEMENT_COUNT.get(elements.length));
        }
        boolean reverseOrder = false;
        String matchingRuleID = null;
        String attributeName = ASN1OctetString.decodeAsOctetString(elements[0]).stringValue();
        block8: for (int i = 1; i < elements.length; ++i) {
            switch (elements[i].getType()) {
                case -128: {
                    matchingRuleID = ASN1OctetString.decodeAsOctetString(elements[i]).stringValue();
                    continue block8;
                }
                case -127: {
                    try {
                        reverseOrder = ASN1Boolean.decodeAsBoolean(elements[i]).booleanValue();
                        continue block8;
                    } catch (Exception e) {
                        Debug.debugException(e);
                        throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_SORT_KEY_REVERSE_NOT_BOOLEAN.get(e), e);
                    }
                }
                default: {
                    throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_SORT_KEY_ELEMENT_INVALID_TYPE.get(StaticUtils.toHex(elements[i].getType())));
                }
            }
        }
        return new SortKey(attributeName, matchingRuleID, reverseOrder);
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("SortKey(attributeName=");
        buffer.append(this.attributeName);
        if (this.matchingRuleID != null) {
            buffer.append(", matchingRuleID=");
            buffer.append(this.matchingRuleID);
        }
        buffer.append(", reverseOrder=");
        buffer.append(this.reverseOrder);
        buffer.append(')');
    }
}

