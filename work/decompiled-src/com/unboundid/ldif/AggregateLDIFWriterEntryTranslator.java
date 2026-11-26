/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldif;

import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldif.LDIFWriterEntryTranslator;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class AggregateLDIFWriterEntryTranslator
implements LDIFWriterEntryTranslator {
    @NotNull
    private final List<LDIFWriterEntryTranslator> translators;

    public AggregateLDIFWriterEntryTranslator(@Nullable LDIFWriterEntryTranslator ... translators) {
        this(StaticUtils.toList(translators));
    }

    public AggregateLDIFWriterEntryTranslator(@Nullable Collection<? extends LDIFWriterEntryTranslator> translators) {
        this.translators = translators == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<LDIFWriterEntryTranslator>(translators));
    }

    @Override
    @Nullable
    public Entry translateEntryToWrite(@Nullable Entry original) {
        if (original == null) {
            return null;
        }
        Entry e = original;
        for (LDIFWriterEntryTranslator t2 : this.translators) {
            e = t2.translateEntryToWrite(e);
            if (e != null) continue;
            return null;
        }
        return e;
    }
}

