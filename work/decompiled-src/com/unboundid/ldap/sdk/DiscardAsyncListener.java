/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.AsyncCompareResultListener;
import com.unboundid.ldap.sdk.AsyncRequestID;
import com.unboundid.ldap.sdk.AsyncResultListener;
import com.unboundid.ldap.sdk.CompareResult;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
final class DiscardAsyncListener
implements AsyncResultListener,
AsyncCompareResultListener {
    @NotNull
    private static final DiscardAsyncListener INSTANCE = new DiscardAsyncListener();

    private DiscardAsyncListener() {
    }

    @NotNull
    static DiscardAsyncListener getInstance() {
        return INSTANCE;
    }

    @Override
    public void ldapResultReceived(@NotNull AsyncRequestID requestID, @NotNull LDAPResult ldapResult) {
    }

    @Override
    public void compareResultReceived(@NotNull AsyncRequestID requestID, @NotNull CompareResult compareResult) {
    }
}

