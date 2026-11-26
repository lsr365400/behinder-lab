/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.BindRequest;
import com.unboundid.ldap.sdk.BindResult;
import com.unboundid.ldap.sdk.ExtendedRequest;
import com.unboundid.ldap.sdk.ExtendedResult;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPInterface;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Closeable;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public interface FullLDAPInterface
extends LDAPInterface,
Closeable {
    @Override
    public void close();

    @NotNull
    public BindResult bind(@Nullable String var1, @Nullable String var2) throws LDAPException;

    @NotNull
    public BindResult bind(@NotNull BindRequest var1) throws LDAPException;

    @NotNull
    public ExtendedResult processExtendedOperation(@NotNull String var1) throws LDAPException;

    @NotNull
    public ExtendedResult processExtendedOperation(@NotNull String var1, @Nullable ASN1OctetString var2) throws LDAPException;

    @NotNull
    public ExtendedResult processExtendedOperation(@NotNull ExtendedRequest var1) throws LDAPException;
}

