/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.migrate.ldapjdk;

import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.NoSuchElementException;

@InternalUseOnly
@Mutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
final class IterableEnumeration<T>
implements Enumeration<T> {
    @NotNull
    private final Iterator<T> iterator;

    IterableEnumeration(@NotNull Iterable<T> i) {
        this.iterator = i.iterator();
    }

    @Override
    public boolean hasMoreElements() {
        return this.iterator.hasNext();
    }

    @Override
    @NotNull
    public T nextElement() throws NoSuchElementException {
        return this.iterator.next();
    }
}

