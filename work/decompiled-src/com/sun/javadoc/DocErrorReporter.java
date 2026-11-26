/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.SourcePosition;

public interface DocErrorReporter {
    public void printError(String var1);

    public void printError(SourcePosition var1, String var2);

    public void printWarning(String var1);

    public void printWarning(SourcePosition var1, String var2);

    public void printNotice(String var1);

    public void printNotice(SourcePosition var1, String var2);
}

