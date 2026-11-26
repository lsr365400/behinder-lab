/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.experimental;

import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.experimental.ExperimentalMessages;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class DraftBeheraLDAPPasswordPolicy10RequestControl
extends Control {
    @NotNull
    public static final String PASSWORD_POLICY_REQUEST_OID = "1.3.6.1.4.1.42.2.27.8.5.1";
    private static final long serialVersionUID = 6495056761590890150L;

    public DraftBeheraLDAPPasswordPolicy10RequestControl() {
        super(PASSWORD_POLICY_REQUEST_OID, false, null);
    }

    public DraftBeheraLDAPPasswordPolicy10RequestControl(boolean isCritical) {
        super(PASSWORD_POLICY_REQUEST_OID, isCritical, null);
    }

    public DraftBeheraLDAPPasswordPolicy10RequestControl(@NotNull Control control) throws LDAPException {
        super(control);
        if (control.hasValue()) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_PWP_REQUEST_HAS_VALUE.get());
        }
    }

    @Override
    @NotNull
    public String getControlName() {
        return ExperimentalMessages.INFO_CONTROL_NAME_PW_POLICY_REQUEST.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("PasswordPolicyRequestControl(isCritical=");
        buffer.append(this.isCritical());
        buffer.append(')');
    }
}

