/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.controls;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Enumerated;
import com.unboundid.asn1.ASN1Exception;
import com.unboundid.asn1.ASN1Integer;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DecodeableControl;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.SearchResult;
import com.unboundid.ldap.sdk.controls.ControlMessages;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class VirtualListViewResponseControl
extends Control
implements DecodeableControl {
    @NotNull
    public static final String VIRTUAL_LIST_VIEW_RESPONSE_OID = "2.16.840.1.113730.3.4.10";
    private static final long serialVersionUID = -534656674756287217L;
    @Nullable
    private final ASN1OctetString contextID;
    private final int contentCount;
    @NotNull
    private final ResultCode resultCode;
    private final int targetPosition;

    VirtualListViewResponseControl() {
        this.targetPosition = -1;
        this.contentCount = -1;
        this.resultCode = null;
        this.contextID = null;
    }

    public VirtualListViewResponseControl(int targetPosition, int contentCount, @NotNull ResultCode resultCode, @Nullable ASN1OctetString contextID) {
        super(VIRTUAL_LIST_VIEW_RESPONSE_OID, false, VirtualListViewResponseControl.encodeValue(targetPosition, contentCount, resultCode, contextID));
        this.targetPosition = targetPosition;
        this.contentCount = contentCount;
        this.resultCode = resultCode;
        this.contextID = contextID;
    }

    public VirtualListViewResponseControl(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) throws LDAPException {
        super(oid, isCritical, value);
        ASN1Sequence valueSequence;
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_VLV_RESPONSE_NO_VALUE.get());
        }
        try {
            ASN1Element valueElement = ASN1Element.decode(value.getValue());
            valueSequence = ASN1Sequence.decodeAsSequence(valueElement);
        } catch (ASN1Exception ae) {
            Debug.debugException(ae);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_VLV_RESPONSE_VALUE_NOT_SEQUENCE.get(ae), ae);
        }
        ASN1Element[] valueElements = valueSequence.elements();
        if (valueElements.length < 3 || valueElements.length > 4) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_VLV_RESPONSE_INVALID_ELEMENT_COUNT.get(valueElements.length));
        }
        try {
            this.targetPosition = ASN1Integer.decodeAsInteger(valueElements[0]).intValue();
        } catch (ASN1Exception ae) {
            Debug.debugException(ae);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_VLV_RESPONSE_FIRST_NOT_INTEGER.get(ae), ae);
        }
        try {
            this.contentCount = ASN1Integer.decodeAsInteger(valueElements[1]).intValue();
        } catch (ASN1Exception ae) {
            Debug.debugException(ae);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_VLV_RESPONSE_SECOND_NOT_INTEGER.get(ae), ae);
        }
        try {
            int rc = ASN1Enumerated.decodeAsEnumerated(valueElements[2]).intValue();
            this.resultCode = ResultCode.valueOf(rc);
        } catch (ASN1Exception ae) {
            Debug.debugException(ae);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_VLV_RESPONSE_THIRD_NOT_ENUM.get(ae), ae);
        }
        this.contextID = valueElements.length == 4 ? ASN1OctetString.decodeAsOctetString(valueElements[3]) : null;
    }

    @Override
    @NotNull
    public VirtualListViewResponseControl decodeControl(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) throws LDAPException {
        return new VirtualListViewResponseControl(oid, isCritical, value);
    }

    @Nullable
    public static VirtualListViewResponseControl get(@NotNull SearchResult result) throws LDAPException {
        Control c = result.getResponseControl(VIRTUAL_LIST_VIEW_RESPONSE_OID);
        if (c == null) {
            return null;
        }
        if (c instanceof VirtualListViewResponseControl) {
            return (VirtualListViewResponseControl)c;
        }
        return new VirtualListViewResponseControl(c.getOID(), c.isCritical(), c.getValue());
    }

    @NotNull
    private static ASN1OctetString encodeValue(int targetPosition, int contentCount, @NotNull ResultCode resultCode, @Nullable ASN1OctetString contextID) {
        ASN1Element[] vlvElements = contextID == null ? new ASN1Element[]{new ASN1Integer(targetPosition), new ASN1Integer(contentCount), new ASN1Enumerated(resultCode.intValue())} : new ASN1Element[]{new ASN1Integer(targetPosition), new ASN1Integer(contentCount), new ASN1Enumerated(resultCode.intValue()), contextID};
        return new ASN1OctetString(new ASN1Sequence(vlvElements).encode());
    }

    public int getTargetPosition() {
        return this.targetPosition;
    }

    public int getContentCount() {
        return this.contentCount;
    }

    @NotNull
    public ResultCode getResultCode() {
        return this.resultCode;
    }

    @Nullable
    public ASN1OctetString getContextID() {
        return this.contextID;
    }

    @Override
    @NotNull
    public String getControlName() {
        return ControlMessages.INFO_CONTROL_NAME_VLV_RESPONSE.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("VirtualListViewResponseControl(targetPosition=");
        buffer.append(this.targetPosition);
        buffer.append(", contentCount=");
        buffer.append(this.contentCount);
        buffer.append(", resultCode=");
        buffer.append(this.resultCode);
        buffer.append(')');
    }
}

