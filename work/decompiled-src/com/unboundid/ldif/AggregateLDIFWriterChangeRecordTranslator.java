/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldif;

import com.unboundid.ldif.LDIFChangeRecord;
import com.unboundid.ldif.LDIFWriterChangeRecordTranslator;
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
public final class AggregateLDIFWriterChangeRecordTranslator
implements LDIFWriterChangeRecordTranslator {
    @NotNull
    private final List<LDIFWriterChangeRecordTranslator> translators;

    public AggregateLDIFWriterChangeRecordTranslator(@Nullable LDIFWriterChangeRecordTranslator ... translators) {
        this(StaticUtils.toList(translators));
    }

    public AggregateLDIFWriterChangeRecordTranslator(@Nullable Collection<? extends LDIFWriterChangeRecordTranslator> translators) {
        this.translators = translators == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<LDIFWriterChangeRecordTranslator>(translators));
    }

    @Override
    @Nullable
    public LDIFChangeRecord translateChangeRecordToWrite(@NotNull LDIFChangeRecord original) {
        if (original == null) {
            return null;
        }
        LDIFChangeRecord r = original;
        for (LDIFWriterChangeRecordTranslator t2 : this.translators) {
            r = t2.translateChangeRecordToWrite(r);
            if (r != null) continue;
            return null;
        }
        return r;
    }
}

