/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.extensions.AllAttributesChangeSelectionCriteria;
import com.unboundid.ldap.sdk.unboundidds.extensions.AnyAttributesChangeSelectionCriteria;
import com.unboundid.ldap.sdk.unboundidds.extensions.ExtOpMessages;
import com.unboundid.ldap.sdk.unboundidds.extensions.IgnoreAttributesChangeSelectionCriteria;
import com.unboundid.ldap.sdk.unboundidds.extensions.NotificationDestinationChangeSelectionCriteria;
import com.unboundid.util.Debug;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_THREADSAFE)
public abstract class ChangelogBatchChangeSelectionCriteria {
    static final byte TYPE_SELECTION_CRITERIA = -89;

    @NotNull
    public final ASN1Element encode() {
        return new ASN1Element(-89, this.encodeInnerElement().encode());
    }

    @NotNull
    protected abstract ASN1Element encodeInnerElement();

    @NotNull
    public static ChangelogBatchChangeSelectionCriteria decode(@NotNull ASN1Element element) throws LDAPException {
        ASN1Element innerElement;
        Validator.ensureNotNull(element);
        try {
            innerElement = ASN1Element.decode(element.getValue());
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_CLBATCH_CHANGE_SELECTION_CRITERIA_DECODE_INNER_FAILURE.get(StaticUtils.getExceptionMessage(e)), e);
        }
        switch (innerElement.getType()) {
            case -95: {
                return AnyAttributesChangeSelectionCriteria.decodeInnerElement(innerElement);
            }
            case -94: {
                return AllAttributesChangeSelectionCriteria.decodeInnerElement(innerElement);
            }
            case -93: {
                return IgnoreAttributesChangeSelectionCriteria.decodeInnerElement(innerElement);
            }
            case -124: {
                return NotificationDestinationChangeSelectionCriteria.decodeInnerElement(innerElement);
            }
        }
        throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_CLBATCH_CHANGE_SELECTION_CRITERIA_UNKNOWN_TYPE.get(StaticUtils.toHex(innerElement.getType())));
    }

    @NotNull
    public final String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public abstract void toString(@NotNull StringBuilder var1);
}

