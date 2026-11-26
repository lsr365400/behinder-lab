/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener;

import com.unboundid.ldap.listener.InMemoryRequestHandler;
import com.unboundid.ldap.sdk.ExtendedRequest;
import com.unboundid.ldap.sdk.ExtendedResult;
import com.unboundid.util.Extensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.List;

@Extensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public abstract class InMemoryExtendedOperationHandler {
    @NotNull
    public abstract String getExtendedOperationHandlerName();

    @NotNull
    public abstract List<String> getSupportedExtendedRequestOIDs();

    @NotNull
    public abstract ExtendedResult processExtendedOperation(@NotNull InMemoryRequestHandler var1, int var2, @NotNull ExtendedRequest var3);

    @NotNull
    public String toString() {
        return this.getExtendedOperationHandlerName();
    }
}

