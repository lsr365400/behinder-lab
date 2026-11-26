/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.ldap.sdk.IntermediateResponse;
import com.unboundid.ldap.sdk.IntermediateResponseListener;
import com.unboundid.ldap.sdk.unboundidds.extensions.ChangelogEntryIntermediateResponse;
import com.unboundid.ldap.sdk.unboundidds.extensions.ChangelogEntryListener;
import com.unboundid.ldap.sdk.unboundidds.extensions.MissingChangelogEntriesIntermediateResponse;
import com.unboundid.util.Debug;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.concurrent.atomic.AtomicInteger;

@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
final class GetChangelogBatchIntermediateResponseListener
implements IntermediateResponseListener {
    private static final long serialVersionUID = -6143619102991670053L;
    @NotNull
    private final AtomicInteger entryCounter;
    @NotNull
    private final ChangelogEntryListener entryListener;

    GetChangelogBatchIntermediateResponseListener(@NotNull ChangelogEntryListener entryListener) {
        this.entryListener = entryListener;
        this.entryCounter = new AtomicInteger(0);
    }

    @Override
    public void intermediateResponseReturned(@NotNull IntermediateResponse intermediateResponse) {
        String oid = intermediateResponse.getOID();
        if (oid == null) {
            this.entryListener.handleOtherIntermediateResponse(intermediateResponse);
            return;
        }
        if (oid.equals("1.3.6.1.4.1.30221.2.6.11")) {
            ChangelogEntryIntermediateResponse r;
            try {
                r = new ChangelogEntryIntermediateResponse(intermediateResponse);
            } catch (Exception e) {
                Debug.debugException(e);
                this.entryListener.handleOtherIntermediateResponse(intermediateResponse);
                return;
            }
            this.entryCounter.incrementAndGet();
            this.entryListener.handleChangelogEntry(r);
        } else if (oid.equals("1.3.6.1.4.1.30221.2.6.12")) {
            MissingChangelogEntriesIntermediateResponse r;
            try {
                r = new MissingChangelogEntriesIntermediateResponse(intermediateResponse);
            } catch (Exception e) {
                Debug.debugException(e);
                this.entryListener.handleOtherIntermediateResponse(intermediateResponse);
                return;
            }
            this.entryListener.handleMissingChangelogEntries(r);
        } else {
            this.entryListener.handleOtherIntermediateResponse(intermediateResponse);
        }
    }

    @NotNull
    ChangelogEntryListener getEntryListener() {
        return this.entryListener;
    }

    int getEntryCount() {
        return this.entryCounter.get();
    }
}

