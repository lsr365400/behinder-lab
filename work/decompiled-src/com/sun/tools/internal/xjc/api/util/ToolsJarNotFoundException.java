/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api.util;

import com.sun.tools.internal.xjc.api.util.Messages;
import java.io.File;

public final class ToolsJarNotFoundException
extends Exception {
    public final File toolsJar;

    public ToolsJarNotFoundException(File toolsJar) {
        super(ToolsJarNotFoundException.calcMessage(toolsJar));
        this.toolsJar = toolsJar;
    }

    private static String calcMessage(File toolsJar) {
        return Messages.TOOLS_JAR_NOT_FOUND.format(toolsJar.getPath());
    }
}

