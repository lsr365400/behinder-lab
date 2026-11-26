/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.controls;

import com.unboundid.asn1.ASN1Element;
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
public final class SimplePagedResultsControl
extends Control
implements DecodeableControl {
    @NotNull
    public static final String PAGED_RESULTS_OID = "1.2.840.113556.1.4.319";
    private static final long serialVersionUID = 2186787148024999291L;
    @NotNull
    private final ASN1OctetString cookie;
    private final int size;

    SimplePagedResultsControl() {
        this.size = 0;
        this.cookie = new ASN1OctetString();
    }

    public SimplePagedResultsControl(int pageSize) {
        super(PAGED_RESULTS_OID, false, SimplePagedResultsControl.encodeValue(pageSize, null));
        this.size = pageSize;
        this.cookie = new ASN1OctetString();
    }

    public SimplePagedResultsControl(int pageSize, boolean isCritical) {
        super(PAGED_RESULTS_OID, isCritical, SimplePagedResultsControl.encodeValue(pageSize, null));
        this.size = pageSize;
        this.cookie = new ASN1OctetString();
    }

    public SimplePagedResultsControl(int pageSize, @Nullable ASN1OctetString cookie) {
        super(PAGED_RESULTS_OID, false, SimplePagedResultsControl.encodeValue(pageSize, cookie));
        this.size = pageSize;
        this.cookie = cookie == null ? new ASN1OctetString() : cookie;
    }

    public SimplePagedResultsControl(int pageSize, @Nullable ASN1OctetString cookie, boolean isCritical) {
        super(PAGED_RESULTS_OID, isCritical, SimplePagedResultsControl.encodeValue(pageSize, cookie));
        this.size = pageSize;
        this.cookie = cookie == null ? new ASN1OctetString() : cookie;
    }

    public SimplePagedResultsControl(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) throws LDAPException {
        super(oid, isCritical, value);
        ASN1Sequence valueSequence;
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_PAGED_RESULTS_NO_VALUE.get());
        }
        try {
            ASN1Element valueElement = ASN1Element.decode(value.getValue());
            valueSequence = ASN1Sequence.decodeAsSequence(valueElement);
        } catch (ASN1Exception ae) {
            Debug.debugException(ae);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_PAGED_RESULTS_VALUE_NOT_SEQUENCE.get(ae), ae);
        }
        ASN1Element[] valueElements = valueSequence.elements();
        if (valueElements.length != 2) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_PAGED_RESULTS_INVALID_ELEMENT_COUNT.get(valueElements.length));
        }
        try {
            this.size = ASN1Integer.decodeAsInteger(valueElements[0]).intValue();
        } catch (ASN1Exception ae) {
            Debug.debugException(ae);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_PAGED_RESULTS_FIRST_NOT_INTEGER.get(ae), ae);
        }
        this.cookie = ASN1OctetString.decodeAsOctetString(valueElements[1]);
    }

    @Override
    @NotNull
    public SimplePagedResultsControl decodeControl(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) throws LDAPException {
        return new SimplePagedResultsControl(oid, isCritical, value);
    }

    @Nullable
    public static SimplePagedResultsControl get(@NotNull SearchResult result) throws LDAPException {
        Control c = result.getResponseControl(PAGED_RESULTS_OID);
        if (c == null) {
            return null;
        }
        if (c instanceof SimplePagedResultsControl) {
            return (SimplePagedResultsControl)c;
        }
        return new SimplePagedResultsControl(c.getOID(), c.isCritical(), c.getValue());
    }

    @NotNull
    private static ASN1OctetString encodeValue(int pageSize, @Nullable ASN1OctetString cookie) {
        ASN1Element[] valueElements = cookie == null ? new ASN1Element[]{new ASN1Integer(pageSize), new ASN1OctetString()} : new ASN1Element[]{new ASN1Integer(pageSize), cookie};
        return new ASN1OctetString(new ASN1Sequence(valueElements).encode());
    }

    public int getSize() {
        return this.size;
    }

    @NotNull
    public ASN1OctetString getCookie() {
        return this.cookie;
    }

    public boolean moreResultsToReturn() {
        return this.cookie.getValue().length > 0;
    }

    @Override
    @NotNull
    public String getControlName() {
        return ControlMessages.INFO_CONTROL_NAME_PAGED_RESULTS.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("SimplePagedResultsControl(pageSize=");
        buffer.append(this.size);
        buffer.append(", isCritical=");
        buffer.append(this.isCritical());
        buffer.append(')');
    }
}

