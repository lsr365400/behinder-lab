/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.ldap.sdk.IntermediateResponse;
import com.unboundid.ldap.sdk.unboundidds.extensions.ChangelogEntryIntermediateResponse;
import com.unboundid.ldap.sdk.unboundidds.extensions.ChangelogEntryListener;
import com.unboundid.ldap.sdk.unboundidds.extensions.GetChangelogBatchExtendedRequest;
import com.unboundid.ldap.sdk.unboundidds.extensions.MissingChangelogEntriesIntermediateResponse;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
final class DefaultChangelogEntryListener
implements ChangelogEntryListener,
Serializable {
    private static final long serialVersionUID = 4372347455698298062L;
    @NotNull
    private final ArrayList<ChangelogEntryIntermediateResponse> entryList;

    DefaultChangelogEntryListener(@NotNull GetChangelogBatchExtendedRequest r) {
        this.entryList = new ArrayList(r.getMaxChanges());
    }

    @Override
    public void handleChangelogEntry(@NotNull ChangelogEntryIntermediateResponse ir) {
        this.entryList.add(ir);
    }

    @Override
    public void handleMissingChangelogEntries(@NotNull MissingChangelogEntriesIntermediateResponse ir) {
    }

    @Override
    public void handleOtherIntermediateResponse(@NotNull IntermediateResponse ir) {
    }

    @NotNull
    List<ChangelogEntryIntermediateResponse> getEntryList() {
        return this.entryList;
    }
}

