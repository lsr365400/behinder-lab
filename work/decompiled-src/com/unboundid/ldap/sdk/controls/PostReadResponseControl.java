/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.controls;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Exception;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DecodeableControl;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.ReadOnlyEntry;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.controls.ControlMessages;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;
import java.util.Collection;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class PostReadResponseControl
extends Control
implements DecodeableControl {
    @NotNull
    public static final String POST_READ_RESPONSE_OID = "1.3.6.1.1.13.2";
    private static final long serialVersionUID = -6918729231330354924L;
    @NotNull
    private final ReadOnlyEntry entry;

    PostReadResponseControl() {
        this.entry = null;
    }

    public PostReadResponseControl(@NotNull ReadOnlyEntry entry) {
        super(POST_READ_RESPONSE_OID, false, PostReadResponseControl.encodeValue(entry));
        this.entry = entry;
    }

    public PostReadResponseControl(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) throws LDAPException {
        super(oid, isCritical, value);
        ASN1Sequence attrSequence;
        ASN1Sequence entrySequence;
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_POST_READ_RESPONSE_NO_VALUE.get());
        }
        try {
            ASN1Element entryElement = ASN1Element.decode(value.getValue());
            entrySequence = ASN1Sequence.decodeAsSequence(entryElement);
        } catch (ASN1Exception ae) {
            Debug.debugException(ae);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_POST_READ_RESPONSE_VALUE_NOT_SEQUENCE.get(ae), ae);
        }
        ASN1Element[] entryElements = entrySequence.elements();
        if (entryElements.length != 2) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_POST_READ_RESPONSE_INVALID_ELEMENT_COUNT.get(entryElements.length));
        }
        String dn = ASN1OctetString.decodeAsOctetString(entryElements[0]).stringValue();
        try {
            attrSequence = ASN1Sequence.decodeAsSequence(entryElements[1]);
        } catch (ASN1Exception ae) {
            Debug.debugException(ae);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_POST_READ_RESPONSE_ATTRIBUTES_NOT_SEQUENCE.get(ae), ae);
        }
        ASN1Element[] attrElements = attrSequence.elements();
        Attribute[] attrs = new Attribute[attrElements.length];
        for (int i = 0; i < attrElements.length; ++i) {
            try {
                attrs[i] = Attribute.decode(ASN1Sequence.decodeAsSequence(attrElements[i]));
                continue;
            } catch (ASN1Exception ae) {
                Debug.debugException(ae);
                throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_POST_READ_RESPONSE_ATTR_NOT_SEQUENCE.get(ae), ae);
            }
        }
        this.entry = new ReadOnlyEntry(dn, attrs);
    }

    @Override
    @NotNull
    public PostReadResponseControl decodeControl(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) throws LDAPException {
        return new PostReadResponseControl(oid, isCritical, value);
    }

    @Nullable
    public static PostReadResponseControl get(@NotNull LDAPResult result) throws LDAPException {
        Control c = result.getResponseControl(POST_READ_RESPONSE_OID);
        if (c == null) {
            return null;
        }
        if (c instanceof PostReadResponseControl) {
            return (PostReadResponseControl)c;
        }
        return new PostReadResponseControl(c.getOID(), c.isCritical(), c.getValue());
    }

    @NotNull
    private static ASN1OctetString encodeValue(@NotNull ReadOnlyEntry entry) {
        Validator.ensureNotNull(entry);
        Collection<Attribute> attrs = entry.getAttributes();
        ArrayList<ASN1Sequence> attrElements = new ArrayList<ASN1Sequence>(attrs.size());
        for (Attribute a : attrs) {
            attrElements.add(a.encode());
        }
        ASN1Element[] entryElements = new ASN1Element[]{new ASN1OctetString(entry.getDN()), new ASN1Sequence(attrElements)};
        return new ASN1OctetString(new ASN1Sequence(entryElements).encode());
    }

    @NotNull
    public ReadOnlyEntry getEntry() {
        return this.entry;
    }

    @Override
    @NotNull
    public String getControlName() {
        return ControlMessages.INFO_CONTROL_NAME_POST_READ_RESPONSE.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("PostReadResponseControl(entry=");
        this.entry.toString(buffer);
        buffer.append(", isCritical=");
        buffer.append(this.isCritical());
        buffer.append(')');
    }
}

