/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.BindResult;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotExtensible
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public class LDAPBindException
extends LDAPException {
    private static final long serialVersionUID = 6545956074186731236L;
    @NotNull
    private final BindResult bindResult;

    public LDAPBindException(@NotNull BindResult bindResult) {
        super(bindResult);
        this.bindResult = bindResult;
    }

    @Override
    @NotNull
    public LDAPResult toLDAPResult() {
        return this.bindResult;
    }

    @NotNull
    public BindResult getBindResult() {
        return this.bindResult;
    }

    @Nullable
    public ASN1OctetString getServerSASLCredentials() {
        return this.bindResult.getServerSASLCredentials();
    }
}

