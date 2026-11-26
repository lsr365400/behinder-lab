/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener.interceptor;

import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedResult;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.IntermediateResponse;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.ReadOnlySearchRequest;
import com.unboundid.ldap.sdk.SearchResultReference;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public interface InMemoryInterceptedSearchResult
extends InMemoryInterceptedResult {
    @NotNull
    public ReadOnlySearchRequest getRequest();

    @Nullable
    public LDAPResult getResult();

    public void setResult(@NotNull LDAPResult var1);

    public void sendSearchEntry(@NotNull Entry var1) throws LDAPException;

    public void sendSearchReference(@NotNull SearchResultReference var1) throws LDAPException;

    public void sendIntermediateResponse(@NotNull IntermediateResponse var1) throws LDAPException;
}

