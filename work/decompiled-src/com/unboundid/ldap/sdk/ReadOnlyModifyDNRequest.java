/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ModifyDNRequest;
import com.unboundid.ldap.sdk.ReadOnlyLDAPRequest;
import com.unboundid.ldif.LDIFModifyDNChangeRecord;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public interface ReadOnlyModifyDNRequest
extends ReadOnlyLDAPRequest {
    @NotNull
    public String getDN();

    @NotNull
    public String getNewRDN();

    public boolean deleteOldRDN();

    @Nullable
    public String getNewSuperiorDN();

    @Override
    @NotNull
    public ModifyDNRequest duplicate();

    @Override
    @NotNull
    public ModifyDNRequest duplicate(@Nullable Control[] var1);

    @NotNull
    public LDIFModifyDNChangeRecord toLDIFChangeRecord();

    @NotNull
    public String[] toLDIF();

    @NotNull
    public String toLDIFString();
}

