/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.ldap.sdk.DN;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.SearchResult;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;
import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class SubtreeDeleterResult
implements Serializable {
    private static final long serialVersionUID = -4801520019525316763L;
    private final boolean subtreeInaccessible;
    @Nullable
    private final LDAPResult setSubtreeAccessibilityError;
    private final long entriesDeleted;
    @Nullable
    private final SearchResult searchError;
    @NotNull
    private final TreeMap<DN, LDAPResult> deleteErrors;

    SubtreeDeleterResult(@Nullable LDAPResult setSubtreeAccessibilityError, boolean subtreeInaccessible, @Nullable SearchResult searchError, long entriesDeleted, @NotNull TreeMap<DN, LDAPResult> deleteErrors) {
        this.setSubtreeAccessibilityError = setSubtreeAccessibilityError;
        this.subtreeInaccessible = subtreeInaccessible;
        this.searchError = searchError;
        this.entriesDeleted = entriesDeleted;
        this.deleteErrors = deleteErrors;
    }

    public boolean completelySuccessful() {
        return this.setSubtreeAccessibilityError == null && !this.subtreeInaccessible && this.searchError == null && this.deleteErrors.isEmpty();
    }

    @Nullable
    public LDAPResult getSetSubtreeAccessibilityError() {
        return this.setSubtreeAccessibilityError;
    }

    public boolean subtreeInaccessible() {
        return this.subtreeInaccessible;
    }

    @Nullable
    public SearchResult getSearchError() {
        return this.searchError;
    }

    public long getEntriesDeleted() {
        return this.entriesDeleted;
    }

    @NotNull
    public SortedMap<DN, LDAPResult> getDeleteErrors() {
        return Collections.unmodifiableSortedMap(this.deleteErrors);
    }

    @NotNull
    public SortedMap<DN, LDAPResult> getDeleteErrorsDescendingMap() {
        return Collections.unmodifiableSortedMap(this.deleteErrors.descendingMap());
    }

    @NotNull
    TreeMap<DN, LDAPResult> getDeleteErrorsTreeMap() {
        return this.deleteErrors;
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("SubtreeDeleterResult=(completelySuccessful=");
        buffer.append(this.completelySuccessful());
        if (this.setSubtreeAccessibilityError != null) {
            buffer.append(", setSubtreeAccessibilityError=");
            this.setSubtreeAccessibilityError.toString(buffer);
        }
        if (this.subtreeInaccessible) {
            buffer.append(", subtreeInaccessible=true");
        }
        if (this.searchError != null) {
            buffer.append(", searchError=");
            this.searchError.toString(buffer);
        }
        buffer.append(", entriesDeleted=");
        buffer.append(this.entriesDeleted);
        if (!this.deleteErrors.isEmpty()) {
            buffer.append(", deleteErrors=");
            buffer.append(this.deleteErrors);
        }
    }
}

