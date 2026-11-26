/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener.interceptor;

import com.unboundid.ldap.listener.interceptor.InMemoryInterceptedRequest;
import com.unboundid.ldap.sdk.AddRequest;
import com.unboundid.ldap.sdk.ReadOnlyAddRequest;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public interface InMemoryInterceptedAddRequest
extends InMemoryInterceptedRequest {
    @NotNull
    public ReadOnlyAddRequest getRequest();

    public void setRequest(@NotNull AddRequest var1);
}

