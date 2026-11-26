/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.ServerSetBlacklistManager;
import com.unboundid.util.NotNull;
import java.util.TimerTask;

final class ServerSetBlacklistManagerTimerTask
extends TimerTask {
    @NotNull
    private final ServerSetBlacklistManager blacklistManager;

    ServerSetBlacklistManagerTimerTask(@NotNull ServerSetBlacklistManager blacklistManager) {
        this.blacklistManager = blacklistManager;
    }

    @Override
    public void run() {
        this.blacklistManager.checkBlacklistedServers();
    }
}

