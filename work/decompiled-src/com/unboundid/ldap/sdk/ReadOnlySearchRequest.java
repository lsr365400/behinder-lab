/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DereferencePolicy;
import com.unboundid.ldap.sdk.Filter;
import com.unboundid.ldap.sdk.ReadOnlyLDAPRequest;
import com.unboundid.ldap.sdk.SearchRequest;
import com.unboundid.ldap.sdk.SearchScope;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.List;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public interface ReadOnlySearchRequest
extends ReadOnlyLDAPRequest {
    @NotNull
    public String getBaseDN();

    @NotNull
    public SearchScope getScope();

    @NotNull
    public DereferencePolicy getDereferencePolicy();

    public int getSizeLimit();

    public int getTimeLimitSeconds();

    public boolean typesOnly();

    @NotNull
    public Filter getFilter();

    @NotNull
    public List<String> getAttributeList();

    @Override
    @NotNull
    public SearchRequest duplicate();

    @Override
    @NotNull
    public SearchRequest duplicate(@Nullable Control[] var1);
}

