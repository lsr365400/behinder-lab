/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.examples;

import com.unboundid.ldap.listener.LDAPListener;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.logging.Handler;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
final class LDAPDebuggerShutdownListener
extends Thread {
    @NotNull
    private final Handler logHandler;
    @NotNull
    private final LDAPListener listener;

    LDAPDebuggerShutdownListener(@NotNull LDAPListener listener, @NotNull Handler logHandler) {
        this.listener = listener;
        this.logHandler = logHandler;
    }

    @Override
    public void run() {
        this.listener.shutDown(true);
        this.logHandler.close();
    }
}

