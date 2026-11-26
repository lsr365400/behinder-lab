/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.CompareRequest;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ReadOnlyLDAPRequest;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public interface ReadOnlyCompareRequest
extends ReadOnlyLDAPRequest {
    @NotNull
    public String getDN();

    @NotNull
    public String getAttributeName();

    @NotNull
    public String getAssertionValue();

    @NotNull
    public byte[] getAssertionValueBytes();

    @NotNull
    public ASN1OctetString getRawAssertionValue();

    @Override
    @NotNull
    public CompareRequest duplicate();

    @Override
    @NotNull
    public CompareRequest duplicate(@Nullable Control[] var1);
}

