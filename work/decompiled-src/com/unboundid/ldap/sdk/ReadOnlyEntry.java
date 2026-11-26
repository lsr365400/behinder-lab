/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.DN;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.schema.Schema;
import com.unboundid.ldif.LDIFException;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.Collection;

@NotExtensible
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public class ReadOnlyEntry
extends Entry {
    private static final long serialVersionUID = -6482574870325012756L;

    public ReadOnlyEntry(@NotNull String dn, @NotNull Attribute ... attributes) {
        this(dn, (Schema)null, attributes);
    }

    public ReadOnlyEntry(@NotNull String dn, @Nullable Schema schema, @NotNull Attribute ... attributes) {
        super(dn, schema, attributes);
    }

    public ReadOnlyEntry(@NotNull DN dn, @NotNull Attribute ... attributes) {
        this(dn, (Schema)null, attributes);
    }

    public ReadOnlyEntry(@NotNull DN dn, @Nullable Schema schema, @NotNull Attribute ... attributes) {
        super(dn, schema, attributes);
    }

    public ReadOnlyEntry(@NotNull String dn, @NotNull Collection<Attribute> attributes) {
        this(dn, null, attributes);
    }

    public ReadOnlyEntry(@NotNull String dn, @Nullable Schema schema, @NotNull Collection<Attribute> attributes) {
        super(dn, schema, attributes);
    }

    public ReadOnlyEntry(@NotNull DN dn, @NotNull Collection<Attribute> attributes) {
        this(dn, null, attributes);
    }

    public ReadOnlyEntry(@NotNull DN dn, @Nullable Schema schema, @NotNull Collection<Attribute> attributes) {
        super(dn, schema, attributes);
    }

    public ReadOnlyEntry(@NotNull Entry entry) {
        super(entry);
    }

    public ReadOnlyEntry(@NotNull String ... ldifLines) throws LDIFException {
        this((Schema)null, ldifLines);
    }

    public ReadOnlyEntry(@Nullable Schema schema, @NotNull String ... ldifLines) throws LDIFException {
        super(schema, ldifLines);
    }

    @Override
    public void setDN(@NotNull String dn) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setDN(@NotNull DN dn) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAttribute(@NotNull Attribute attribute) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAttribute(@NotNull String attributeName, @NotNull String attributeValue) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAttribute(@NotNull String attributeName, @NotNull byte[] attributeValue) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAttribute(@NotNull String attributeName, @NotNull String ... attributeValues) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAttribute(@NotNull String attributeName, @NotNull byte[] ... attributeValues) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAttribute(@NotNull String attributeName) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAttributeValue(@NotNull String attributeName, @NotNull String attributeValue) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAttributeValue(@NotNull String attributeName, @NotNull byte[] attributeValue) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAttributeValues(@NotNull String attributeName, @NotNull String ... attributeValues) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAttributeValues(@NotNull String attributeName, @NotNull byte[] ... attributeValues) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAttribute(@NotNull Attribute attribute) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAttribute(@NotNull String attributeName, @NotNull String attributeValue) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAttribute(@NotNull String attributeName, @NotNull byte[] attributeValue) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAttribute(@NotNull String attributeName, @NotNull String ... attributeValues) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAttribute(@NotNull String attributeName, @NotNull byte[] ... attributeValues) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }
}

