/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.AddRequest;
import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.CompareRequest;
import com.unboundid.ldap.sdk.CompareResult;
import com.unboundid.ldap.sdk.DeleteRequest;
import com.unboundid.ldap.sdk.DereferencePolicy;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.Filter;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.LDAPSearchException;
import com.unboundid.ldap.sdk.Modification;
import com.unboundid.ldap.sdk.ModifyDNRequest;
import com.unboundid.ldap.sdk.ModifyRequest;
import com.unboundid.ldap.sdk.ReadOnlyAddRequest;
import com.unboundid.ldap.sdk.ReadOnlyCompareRequest;
import com.unboundid.ldap.sdk.ReadOnlyDeleteRequest;
import com.unboundid.ldap.sdk.ReadOnlyModifyDNRequest;
import com.unboundid.ldap.sdk.ReadOnlyModifyRequest;
import com.unboundid.ldap.sdk.ReadOnlySearchRequest;
import com.unboundid.ldap.sdk.RootDSE;
import com.unboundid.ldap.sdk.SearchRequest;
import com.unboundid.ldap.sdk.SearchResult;
import com.unboundid.ldap.sdk.SearchResultEntry;
import com.unboundid.ldap.sdk.SearchResultListener;
import com.unboundid.ldap.sdk.SearchScope;
import com.unboundid.ldap.sdk.schema.Schema;
import com.unboundid.ldif.LDIFException;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.Collection;
import java.util.List;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public interface LDAPInterface {
    @Nullable
    public RootDSE getRootDSE() throws LDAPException;

    @Nullable
    public Schema getSchema() throws LDAPException;

    @Nullable
    public Schema getSchema(@Nullable String var1) throws LDAPException;

    @Nullable
    public SearchResultEntry getEntry(@NotNull String var1) throws LDAPException;

    @Nullable
    public SearchResultEntry getEntry(@NotNull String var1, @Nullable String ... var2) throws LDAPException;

    @NotNull
    public LDAPResult add(@NotNull String var1, @NotNull Attribute ... var2) throws LDAPException;

    @NotNull
    public LDAPResult add(@NotNull String var1, @NotNull Collection<Attribute> var2) throws LDAPException;

    @NotNull
    public LDAPResult add(@NotNull Entry var1) throws LDAPException;

    @NotNull
    public LDAPResult add(@NotNull String ... var1) throws LDIFException, LDAPException;

    @NotNull
    public LDAPResult add(@NotNull AddRequest var1) throws LDAPException;

    @NotNull
    public LDAPResult add(@NotNull ReadOnlyAddRequest var1) throws LDAPException;

    @NotNull
    public CompareResult compare(@NotNull String var1, @NotNull String var2, @NotNull String var3) throws LDAPException;

    @NotNull
    public CompareResult compare(@NotNull CompareRequest var1) throws LDAPException;

    @NotNull
    public CompareResult compare(@NotNull ReadOnlyCompareRequest var1) throws LDAPException;

    @NotNull
    public LDAPResult delete(@NotNull String var1) throws LDAPException;

    @NotNull
    public LDAPResult delete(@NotNull DeleteRequest var1) throws LDAPException;

    @NotNull
    public LDAPResult delete(@NotNull ReadOnlyDeleteRequest var1) throws LDAPException;

    @NotNull
    public LDAPResult modify(@NotNull String var1, @NotNull Modification var2) throws LDAPException;

    @NotNull
    public LDAPResult modify(@NotNull String var1, @NotNull Modification ... var2) throws LDAPException;

    @NotNull
    public LDAPResult modify(@NotNull String var1, @NotNull List<Modification> var2) throws LDAPException;

    @NotNull
    public LDAPResult modify(@NotNull String ... var1) throws LDIFException, LDAPException;

    @NotNull
    public LDAPResult modify(@NotNull ModifyRequest var1) throws LDAPException;

    @NotNull
    public LDAPResult modify(@NotNull ReadOnlyModifyRequest var1) throws LDAPException;

    @NotNull
    public LDAPResult modifyDN(@NotNull String var1, @NotNull String var2, boolean var3) throws LDAPException;

    @NotNull
    public LDAPResult modifyDN(@NotNull String var1, @NotNull String var2, boolean var3, @Nullable String var4) throws LDAPException;

    @NotNull
    public LDAPResult modifyDN(@NotNull ModifyDNRequest var1) throws LDAPException;

    @NotNull
    public LDAPResult modifyDN(@NotNull ReadOnlyModifyDNRequest var1) throws LDAPException;

    @NotNull
    public SearchResult search(@NotNull String var1, @NotNull SearchScope var2, @NotNull String var3, @Nullable String ... var4) throws LDAPSearchException;

    @NotNull
    public SearchResult search(@NotNull String var1, @NotNull SearchScope var2, @NotNull Filter var3, @Nullable String ... var4) throws LDAPSearchException;

    @NotNull
    public SearchResult search(@Nullable SearchResultListener var1, @NotNull String var2, @NotNull SearchScope var3, @NotNull String var4, @Nullable String ... var5) throws LDAPSearchException;

    @NotNull
    public SearchResult search(@Nullable SearchResultListener var1, @NotNull String var2, @NotNull SearchScope var3, @NotNull Filter var4, @Nullable String ... var5) throws LDAPSearchException;

    @NotNull
    public SearchResult search(@NotNull String var1, @NotNull SearchScope var2, @NotNull DereferencePolicy var3, int var4, int var5, boolean var6, @NotNull String var7, @Nullable String ... var8) throws LDAPSearchException;

    @NotNull
    public SearchResult search(@NotNull String var1, @NotNull SearchScope var2, @NotNull DereferencePolicy var3, int var4, int var5, boolean var6, @NotNull Filter var7, @Nullable String ... var8) throws LDAPSearchException;

    @NotNull
    public SearchResult search(@Nullable SearchResultListener var1, @NotNull String var2, @NotNull SearchScope var3, @NotNull DereferencePolicy var4, int var5, int var6, boolean var7, @NotNull String var8, @Nullable String ... var9) throws LDAPSearchException;

    @NotNull
    public SearchResult search(@Nullable SearchResultListener var1, @NotNull String var2, @NotNull SearchScope var3, @NotNull DereferencePolicy var4, int var5, int var6, boolean var7, @NotNull Filter var8, @Nullable String ... var9) throws LDAPSearchException;

    @NotNull
    public SearchResult search(@NotNull SearchRequest var1) throws LDAPSearchException;

    @NotNull
    public SearchResult search(@NotNull ReadOnlySearchRequest var1) throws LDAPSearchException;

    @Nullable
    public SearchResultEntry searchForEntry(@NotNull String var1, @NotNull SearchScope var2, @NotNull String var3, @Nullable String ... var4) throws LDAPSearchException;

    @Nullable
    public SearchResultEntry searchForEntry(@NotNull String var1, @NotNull SearchScope var2, @NotNull Filter var3, @Nullable String ... var4) throws LDAPSearchException;

    @Nullable
    public SearchResultEntry searchForEntry(@NotNull String var1, @NotNull SearchScope var2, @NotNull DereferencePolicy var3, int var4, boolean var5, @NotNull String var6, @Nullable String ... var7) throws LDAPSearchException;

    @Nullable
    public SearchResultEntry searchForEntry(@NotNull String var1, @NotNull SearchScope var2, @NotNull DereferencePolicy var3, int var4, boolean var5, @NotNull Filter var6, @Nullable String ... var7) throws LDAPSearchException;

    @Nullable
    public SearchResultEntry searchForEntry(@NotNull SearchRequest var1) throws LDAPSearchException;

    @Nullable
    public SearchResultEntry searchForEntry(@NotNull ReadOnlySearchRequest var1) throws LDAPSearchException;
}

