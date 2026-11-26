/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.controls;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.controls.ControlMessages;
import com.unboundid.ldap.sdk.controls.MatchedValuesFilter;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.List;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class MatchedValuesRequestControl
extends Control {
    @NotNull
    public static final String MATCHED_VALUES_REQUEST_OID = "1.2.826.0.1.3344810.2.3";
    private static final long serialVersionUID = 6799850686547208774L;
    @NotNull
    private final MatchedValuesFilter[] filters;

    public MatchedValuesRequestControl(@NotNull MatchedValuesFilter ... filters) {
        this(false, filters);
    }

    public MatchedValuesRequestControl(@NotNull List<MatchedValuesFilter> filters) {
        this(false, filters);
    }

    public MatchedValuesRequestControl(boolean isCritical, @NotNull MatchedValuesFilter ... filters) {
        super(MATCHED_VALUES_REQUEST_OID, isCritical, MatchedValuesRequestControl.encodeValue(filters));
        this.filters = filters;
    }

    public MatchedValuesRequestControl(boolean isCritical, @NotNull List<MatchedValuesFilter> filters) {
        this(isCritical, filters.toArray(new MatchedValuesFilter[filters.size()]));
    }

    public MatchedValuesRequestControl(@NotNull Control control) throws LDAPException {
        super(control);
        ASN1OctetString value = control.getValue();
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_MV_REQUEST_NO_VALUE.get());
        }
        try {
            ASN1Element valueElement = ASN1Element.decode(value.getValue());
            ASN1Element[] filterElements = ASN1Sequence.decodeAsSequence(valueElement).elements();
            this.filters = new MatchedValuesFilter[filterElements.length];
            for (int i = 0; i < filterElements.length; ++i) {
                this.filters[i] = MatchedValuesFilter.decode(filterElements[i]);
            }
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_MV_REQUEST_CANNOT_DECODE.get(e), e);
        }
    }

    @NotNull
    private static ASN1OctetString encodeValue(@NotNull MatchedValuesFilter[] filters) {
        Validator.ensureNotNull(filters);
        Validator.ensureTrue(filters.length > 0, "MatchedValuesRequestControl.filters must not be empty.");
        ASN1Element[] elements = new ASN1Element[filters.length];
        for (int i = 0; i < filters.length; ++i) {
            elements[i] = filters[i].encode();
        }
        return new ASN1OctetString(new ASN1Sequence(elements).encode());
    }

    @NotNull
    public MatchedValuesFilter[] getFilters() {
        return this.filters;
    }

    @Override
    @NotNull
    public String getControlName() {
        return ControlMessages.INFO_CONTROL_NAME_MATCHED_VALUES_REQUEST.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("MatchedValuesRequestControl(filters={");
        for (int i = 0; i < this.filters.length; ++i) {
            if (i > 0) {
                buffer.append(", ");
            }
            buffer.append('\'');
            this.filters[i].toString(buffer);
            buffer.append('\'');
        }
        buffer.append("}, isCritical=");
        buffer.append(this.isCritical());
        buffer.append(')');
    }
}

