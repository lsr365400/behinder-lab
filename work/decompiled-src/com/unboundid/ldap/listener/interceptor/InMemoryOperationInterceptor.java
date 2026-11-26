/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener.interceptor;

import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedAddRequest;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedAddResult;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedCompareRequest;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedCompareResult;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedDeleteRequest;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedDeleteResult;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedExtendedRequest;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedExtendedResult;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedIntermediateResponse;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedModifyDNRequest;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedModifyDNResult;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedModifyRequest;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedModifyResult;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedSASLBindRequest;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedSASLBindResult;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedSearchEntry;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedSearchReference;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedSearchRequest;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedSearchResult;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedSimpleBindRequest;
import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedSimpleBindResult;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.util.Extensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@Extensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_THREADSAFE)
public abstract class InMemoryOperationInterceptor {
    public void processAddRequest(@NotNull InMemoryInterceptedAddRequest request) throws LDAPException {
    }

    public void processAddResult(@NotNull InMemoryInterceptedAddResult result) {
    }

    public void processSimpleBindRequest(@NotNull InMemoryInterceptedSimpleBindRequest request) throws LDAPException {
    }

    public void processSimpleBindResult(@NotNull InMemoryInterceptedSimpleBindResult result) {
    }

    public void processSASLBindRequest(@NotNull InMemoryInterceptedSASLBindRequest request) throws LDAPException {
    }

    public void processSASLBindResult(@NotNull InMemoryInterceptedSASLBindResult result) {
    }

    public void processCompareRequest(@NotNull InMemoryInterceptedCompareRequest request) throws LDAPException {
    }

    public void processCompareResult(@NotNull InMemoryInterceptedCompareResult result) {
    }

    public void processDeleteRequest(@NotNull InMemoryInterceptedDeleteRequest request) throws LDAPException {
    }

    public void processDeleteResult(@NotNull InMemoryInterceptedDeleteResult result) {
    }

    public void processExtendedRequest(@NotNull InMemoryInterceptedExtendedRequest request) throws LDAPException {
    }

    public void processExtendedResult(@NotNull InMemoryInterceptedExtendedResult result) {
    }

    public void processModifyRequest(@NotNull InMemoryInterceptedModifyRequest request) throws LDAPException {
    }

    public void processModifyResult(@NotNull InMemoryInterceptedModifyResult result) {
    }

    public void processModifyDNRequest(@NotNull InMemoryInterceptedModifyDNRequest request) throws LDAPException {
    }

    public void processModifyDNResult(@NotNull InMemoryInterceptedModifyDNResult result) {
    }

    public void processSearchRequest(@NotNull InMemoryInterceptedSearchRequest request) throws LDAPException {
    }

    public void processSearchEntry(@NotNull InMemoryInterceptedSearchEntry entry) {
    }

    public void processSearchReference(@NotNull InMemoryInterceptedSearchReference reference) {
    }

    public void processSearchResult(@NotNull InMemoryInterceptedSearchResult result) {
    }

    public void processIntermediateResponse(@NotNull InMemoryInterceptedIntermediateResponse response) {
    }
}

