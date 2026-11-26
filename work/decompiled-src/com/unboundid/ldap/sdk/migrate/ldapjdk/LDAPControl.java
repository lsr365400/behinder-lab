/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.migrate.ldapjdk;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.util.Extensible;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@Extensible
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public class LDAPControl
implements Serializable {
    @NotNull
    public static final String MANAGEDSAIT = "2.16.840.1.113730.3.4.2";
    @NotNull
    public static final String PWEXPIRED = "2.16.840.1.113730.3.4.4";
    @NotNull
    public static final String PWEXPIRING = "2.16.840.1.113730.3.4.5";
    private static final long serialVersionUID = 7828506470553016637L;
    private final boolean isCritical;
    @Nullable
    private final byte[] value;
    @NotNull
    private final String oid;

    public LDAPControl(@NotNull Control control) {
        this.oid = control.getOID();
        this.isCritical = control.isCritical();
        this.value = (byte[])(control.hasValue() ? control.getValue().getValue() : null);
    }

    public LDAPControl(@NotNull String id, boolean critical, @Nullable byte[] vals) {
        this.oid = id;
        this.isCritical = critical;
        this.value = vals;
    }

    @NotNull
    public String getID() {
        return this.oid;
    }

    public boolean isCritical() {
        return this.isCritical;
    }

    @Nullable
    public byte[] getValue() {
        return this.value;
    }

    @NotNull
    public final Control toControl() {
        if (this.value == null) {
            return new Control(this.oid, this.isCritical, null);
        }
        return new Control(this.oid, this.isCritical, new ASN1OctetString(this.value));
    }

    @Nullable
    public static Control[] toControls(@Nullable LDAPControl[] ldapControls) {
        if (ldapControls == null) {
            return null;
        }
        Control[] controls = new Control[ldapControls.length];
        for (int i = 0; i < ldapControls.length; ++i) {
            controls[i] = ldapControls[i].toControl();
        }
        return controls;
    }

    @Nullable
    public static LDAPControl[] toLDAPControls(@Nullable Control[] controls) {
        if (controls == null) {
            return null;
        }
        LDAPControl[] ldapControls = new LDAPControl[controls.length];
        for (int i = 0; i < controls.length; ++i) {
            ldapControls[i] = new LDAPControl(controls[i]);
        }
        return ldapControls;
    }

    @NotNull
    public LDAPControl duplicate() {
        return new LDAPControl(this.oid, this.isCritical, this.value);
    }

    @NotNull
    public String toString() {
        return this.toControl().toString();
    }
}

