/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.controls;

import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.controls.ControlMessages;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class VirtualAttributesOnlyRequestControl
extends Control {
    @NotNull
    public static final String VIRTUAL_ATTRIBUTES_ONLY_REQUEST_OID = "2.16.840.1.113730.3.4.19";
    private static final long serialVersionUID = 1509094615426408618L;

    public VirtualAttributesOnlyRequestControl() {
        this(false);
    }

    public VirtualAttributesOnlyRequestControl(boolean isCritical) {
        super(VIRTUAL_ATTRIBUTES_ONLY_REQUEST_OID, isCritical, null);
    }

    public VirtualAttributesOnlyRequestControl(@NotNull Control control) throws LDAPException {
        super(control);
        if (control.hasValue()) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_VIRTUAL_ATTRS_ONLY_REQUEST_HAS_VALUE.get());
        }
    }

    @Override
    @NotNull
    public String getControlName() {
        return ControlMessages.INFO_CONTROL_NAME_VIRTUAL_ATTRS_ONLY_REQUEST.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("VirtualAttributesOnlyRequestControl(isCritical=");
        buffer.append(this.isCritical());
        buffer.append(')');
    }
}

