/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.BindResult;
import com.unboundid.ldap.sdk.LDAPBindException;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class SASLBindInProgressException
extends LDAPBindException {
    private static final long serialVersionUID = -2483660992461709721L;

    SASLBindInProgressException(@NotNull BindResult bindResult) {
        super(bindResult);
    }

    @Override
    @NotNull
    public BindResult getBindResult() {
        return super.getBindResult();
    }

    @Override
    @Nullable
    public ASN1OctetString getServerSASLCredentials() {
        return super.getServerSASLCredentials();
    }
}

