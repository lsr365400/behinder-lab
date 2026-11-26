/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.util.CommandLineTool;
import com.unboundid.util.NotNull;
import java.util.concurrent.atomic.AtomicReference;

final class CommandLineToolShutdownHook
extends Thread {
    @NotNull
    private final AtomicReference<ResultCode> resultCodeRef;
    @NotNull
    private final CommandLineTool tool;

    CommandLineToolShutdownHook(@NotNull CommandLineTool tool, @NotNull AtomicReference<ResultCode> resultCodeRef) {
        this.tool = tool;
        this.resultCodeRef = resultCodeRef;
    }

    @Override
    public void run() {
        this.tool.doShutdownHookProcessing(this.resultCodeRef.get());
    }
}

