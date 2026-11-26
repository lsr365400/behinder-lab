/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldif;

import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.EntrySource;
import com.unboundid.ldap.sdk.EntrySourceException;
import com.unboundid.ldif.LDIFException;
import com.unboundid.ldif.LDIFReader;
import com.unboundid.util.Debug;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.concurrent.atomic.AtomicBoolean;

@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class LDIFEntrySource
extends EntrySource {
    @NotNull
    private final AtomicBoolean closed;
    @NotNull
    private final LDIFReader ldifReader;

    public LDIFEntrySource(@NotNull LDIFReader ldifReader) {
        Validator.ensureNotNull(ldifReader);
        this.ldifReader = ldifReader;
        this.closed = new AtomicBoolean(false);
    }

    @Override
    @Nullable
    public Entry nextEntry() throws EntrySourceException {
        if (this.closed.get()) {
            return null;
        }
        try {
            Entry e = this.ldifReader.readEntry();
            if (e == null) {
                this.close();
            }
            return e;
        } catch (LDIFException le) {
            Debug.debugException(le);
            if (le.mayContinueReading()) {
                throw new EntrySourceException(true, (Throwable)le);
            }
            this.close();
            throw new EntrySourceException(false, (Throwable)le);
        } catch (Exception e) {
            Debug.debugException(e);
            this.close();
            throw new EntrySourceException(false, (Throwable)e);
        }
    }

    @Override
    public void close() {
        if (this.closed.compareAndSet(false, true)) {
            try {
                this.ldifReader.close();
            } catch (Exception e) {
                Debug.debugException(e);
            }
        }
    }
}

