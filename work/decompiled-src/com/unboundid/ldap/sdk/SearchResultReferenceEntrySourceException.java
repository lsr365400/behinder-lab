/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.EntrySourceException;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.SearchResultReference;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class SearchResultReferenceEntrySourceException
extends EntrySourceException {
    private static final long serialVersionUID = 4389660042011914324L;
    @NotNull
    private final SearchResultReference searchReference;

    public SearchResultReferenceEntrySourceException(@NotNull SearchResultReference searchReference) {
        super(true, (Throwable)new LDAPException(ResultCode.REFERRAL, ResultCode.REFERRAL.getName(), null, searchReference.getReferralURLs(), searchReference.getControls(), null));
        this.searchReference = searchReference;
    }

    @NotNull
    public SearchResultReference getSearchReference() {
        return this.searchReference;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("SearchResultReferenceEntrySourceException(searchReference=");
        this.searchReference.toString(buffer);
        buffer.append("')");
    }
}

