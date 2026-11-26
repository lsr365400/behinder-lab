/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Null;
import com.unboundid.ldap.sdk.unboundidds.extensions.ReplaceCertificateTrustBehavior;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_THREADSAFE)
public final class JVMDefaultReplaceCertificateTrustBehavior
extends ReplaceCertificateTrustBehavior {
    static final byte TYPE_TRUST_BEHAVIOR = -123;
    @NotNull
    private static final JVMDefaultReplaceCertificateTrustBehavior INSTANCE = new JVMDefaultReplaceCertificateTrustBehavior();
    private static final long serialVersionUID = -152041578618539580L;

    private JVMDefaultReplaceCertificateTrustBehavior() {
    }

    @NotNull
    public static JVMDefaultReplaceCertificateTrustBehavior getInstance() {
        return INSTANCE;
    }

    @Override
    @NotNull
    public ASN1Element encode() {
        return new ASN1Null(-123);
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("JVMDefaultReplaceCertificateTrustBehavior()");
    }
}

