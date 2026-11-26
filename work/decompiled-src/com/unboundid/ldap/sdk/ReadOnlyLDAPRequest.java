/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPRequest;
import com.unboundid.ldap.sdk.ReferralConnector;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;
import java.util.List;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public interface ReadOnlyLDAPRequest
extends Serializable {
    @NotNull
    public Control[] getControls();

    @NotNull
    public List<Control> getControlList();

    public boolean hasControl();

    public boolean hasControl(@NotNull String var1);

    @Nullable
    public Control getControl(@NotNull String var1);

    public long getResponseTimeoutMillis(@Nullable LDAPConnection var1);

    public boolean followReferrals(@NotNull LDAPConnection var1);

    @NotNull
    public ReferralConnector getReferralConnector(@NotNull LDAPConnection var1);

    @NotNull
    public LDAPRequest duplicate();

    @NotNull
    public LDAPRequest duplicate(@Nullable Control[] var1);

    @NotNull
    public String toString();

    public void toString(@NotNull StringBuilder var1);

    public void toCode(@NotNull List<String> var1, @NotNull String var2, int var3, boolean var4);
}

