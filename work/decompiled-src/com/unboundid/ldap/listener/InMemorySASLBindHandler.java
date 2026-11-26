/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.listener.InMemoryRequestHandler;
import com.unboundid.ldap.sdk.BindResult;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DN;
import com.unboundid.util.Extensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.List;

@Extensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public abstract class InMemorySASLBindHandler {
    @NotNull
    public abstract String getSASLMechanismName();

    @NotNull
    public abstract BindResult processSASLBind(@NotNull InMemoryRequestHandler var1, int var2, @NotNull DN var3, @Nullable ASN1OctetString var4, @NotNull List<Control> var5);

    @NotNull
    public String toString() {
        return "InMemorySASLBindHandler(mechanismName='" + this.getSASLMechanismName() + ')';
    }
}

