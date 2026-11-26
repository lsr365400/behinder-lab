/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener.interceptor;

import com.unboundid.ldap.sdk.ExtendedResult;
import com.unboundid.ldap.sdk.IntermediateResponse;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public interface InMemoryInterceptedRequest {
    public long getConnectionID();

    @Nullable
    public String getConnectedAddress();

    public int getConnectedPort();

    public int getMessageID();

    public void sendIntermediateResponse(@NotNull IntermediateResponse var1) throws LDAPException;

    public void sendUnsolicitedNotification(@NotNull ExtendedResult var1) throws LDAPException;

    @Nullable
    public Object getProperty(@NotNull String var1);

    @Nullable
    public Object setProperty(@NotNull String var1, @Nullable Object var2);
}

