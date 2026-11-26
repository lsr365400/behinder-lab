/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DeleteRequest;
import com.unboundid.ldap.sdk.ReadOnlyLDAPRequest;
import com.unboundid.ldif.LDIFDeleteChangeRecord;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public interface ReadOnlyDeleteRequest
extends ReadOnlyLDAPRequest {
    @NotNull
    public String getDN();

    @Override
    @NotNull
    public DeleteRequest duplicate();

    @Override
    @NotNull
    public DeleteRequest duplicate(@Nullable Control[] var1);

    @NotNull
    public LDIFDeleteChangeRecord toLDIFChangeRecord();

    @NotNull
    public String[] toLDIF();

    @NotNull
    public String toLDIFString();
}

