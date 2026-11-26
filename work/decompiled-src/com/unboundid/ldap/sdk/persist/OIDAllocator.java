/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.persist;

import com.unboundid.util.Extensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@Extensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_THREADSAFE)
public abstract class OIDAllocator
implements Serializable {
    private static final long serialVersionUID = -2031217984148568974L;

    @NotNull
    public abstract String allocateAttributeTypeOID(@NotNull String var1);

    @NotNull
    public abstract String allocateObjectClassOID(@NotNull String var1);
}

