/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.AsyncCompareResultListener;
import com.unboundid.ldap.sdk.AsyncRequestID;
import com.unboundid.ldap.sdk.CompareResult;
import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class BasicAsyncCompareResultListener
implements AsyncCompareResultListener,
Serializable {
    private static final long serialVersionUID = 8119461093491566432L;
    @Nullable
    private volatile CompareResult compareResult = null;

    @Override
    @InternalUseOnly
    public void compareResultReceived(@NotNull AsyncRequestID requestID, @NotNull CompareResult compareResult) {
        this.compareResult = compareResult;
    }

    @Nullable
    public CompareResult getCompareResult() {
        return this.compareResult;
    }
}

