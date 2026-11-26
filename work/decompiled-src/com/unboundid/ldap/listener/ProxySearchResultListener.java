/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener;

import com.unboundid.ldap.listener.LDAPListenerClientConnection;
import com.unboundid.ldap.protocol.SearchResultReferenceProtocolOp;
import com.unboundid.ldap.sdk.SearchResultEntry;
import com.unboundid.ldap.sdk.SearchResultListener;
import com.unboundid.ldap.sdk.SearchResultReference;
import com.unboundid.util.Debug;
import com.unboundid.util.NotNull;
import java.util.Arrays;

final class ProxySearchResultListener
implements SearchResultListener {
    private static final long serialVersionUID = -1581507251328572490L;
    private final int messageID;
    @NotNull
    private final LDAPListenerClientConnection clientConnection;

    ProxySearchResultListener(@NotNull LDAPListenerClientConnection clientConnection, int messageID) {
        this.clientConnection = clientConnection;
        this.messageID = messageID;
    }

    @Override
    public void searchEntryReturned(@NotNull SearchResultEntry searchEntry) {
        try {
            this.clientConnection.sendSearchResultEntry(this.messageID, searchEntry, searchEntry.getControls());
        } catch (Exception e) {
            Debug.debugException(e);
        }
    }

    @Override
    public void searchReferenceReturned(@NotNull SearchResultReference searchReference) {
        try {
            SearchResultReferenceProtocolOp searchResultReferenceProtocolOp = new SearchResultReferenceProtocolOp(Arrays.asList(searchReference.getReferralURLs()));
            this.clientConnection.sendSearchResultReference(this.messageID, searchResultReferenceProtocolOp, searchReference.getControls());
        } catch (Exception e) {
            Debug.debugException(e);
        }
    }
}

