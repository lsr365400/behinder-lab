/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.AsyncRequestID;
import com.unboundid.ldap.sdk.AsyncResultListener;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class BasicAsyncResultListener
implements AsyncResultListener,
Serializable {
    private static final long serialVersionUID = -2701328904233458257L;
    @Nullable
    private volatile LDAPResult ldapResult = null;

    @Override
    @InternalUseOnly
    public void ldapResultReceived(@NotNull AsyncRequestID requestID, @NotNull LDAPResult ldapResult) {
        this.ldapResult = ldapResult;
    }

    @Nullable
    public LDAPResult getLDAPResult() {
        return this.ldapResult;
    }
}

