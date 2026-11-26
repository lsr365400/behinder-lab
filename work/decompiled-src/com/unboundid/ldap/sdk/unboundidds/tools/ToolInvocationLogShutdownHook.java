/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.tools;

import com.unboundid.ldap.sdk.unboundidds.tools.ToolInvocationLogDetails;
import com.unboundid.ldap.sdk.unboundidds.tools.ToolInvocationLogger;
import com.unboundid.ldap.sdk.unboundidds.tools.ToolMessages;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class ToolInvocationLogShutdownHook
extends Thread {
    @NotNull
    private final ToolInvocationLogDetails logDetails;

    public ToolInvocationLogShutdownHook(@NotNull ToolInvocationLogDetails logDetails) {
        this.logDetails = logDetails;
    }

    @Override
    public void run() {
        ToolInvocationLogger.logCompletionMessage(this.logDetails, null, ToolMessages.INFO_TOOL_INTERRUPTED_BY_JVM_SHUTDOWN.get());
    }
}

