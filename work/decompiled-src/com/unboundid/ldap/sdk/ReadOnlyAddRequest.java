/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.matchingrules.MatchingRule;
import com.unboundid.ldap.sdk.AddRequest;
import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.ReadOnlyLDAPRequest;
import com.unboundid.ldif.LDIFAddChangeRecord;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.List;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public interface ReadOnlyAddRequest
extends ReadOnlyLDAPRequest {
    @NotNull
    public String getDN();

    @NotNull
    public List<Attribute> getAttributes();

    @Nullable
    public Attribute getAttribute(@NotNull String var1);

    public boolean hasAttribute(@NotNull String var1);

    public boolean hasAttribute(@NotNull Attribute var1);

    public boolean hasAttributeValue(@NotNull String var1, @NotNull String var2);

    public boolean hasAttributeValue(@NotNull String var1, @NotNull String var2, @NotNull MatchingRule var3);

    public boolean hasAttributeValue(@NotNull String var1, @NotNull byte[] var2);

    public boolean hasAttributeValue(@NotNull String var1, @NotNull byte[] var2, @NotNull MatchingRule var3);

    public boolean hasObjectClass(@NotNull String var1);

    @NotNull
    public Entry toEntry();

    @Override
    @NotNull
    public AddRequest duplicate();

    @Override
    @NotNull
    public AddRequest duplicate(@Nullable Control[] var1);

    @NotNull
    public LDIFAddChangeRecord toLDIFChangeRecord();

    @NotNull
    public String[] toLDIF();

    @NotNull
    public String toLDIFString();
}

