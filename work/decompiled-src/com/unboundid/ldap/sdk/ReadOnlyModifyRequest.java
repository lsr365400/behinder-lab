/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.Modification;
import com.unboundid.ldap.sdk.ModifyRequest;
import com.unboundid.ldap.sdk.ReadOnlyLDAPRequest;
import com.unboundid.ldif.LDIFModifyChangeRecord;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.List;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public interface ReadOnlyModifyRequest
extends ReadOnlyLDAPRequest {
    @NotNull
    public String getDN();

    @NotNull
    public List<Modification> getModifications();

    @Override
    @NotNull
    public ModifyRequest duplicate();

    @Override
    @NotNull
    public ModifyRequest duplicate(@Nullable Control[] var1);

    @NotNull
    public LDIFModifyChangeRecord toLDIFChangeRecord();

    @NotNull
    public String[] toLDIF();

    @NotNull
    public String toLDIFString();
}

