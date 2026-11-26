/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.javadoc.ClassDoc;
import com.sun.tools.doclets.internal.toolkit.Content;
import java.io.IOException;

public interface ProfilePackageSummaryWriter {
    public Content getPackageHeader(String var1);

    public Content getContentHeader();

    public Content getSummaryHeader();

    public void addClassesSummary(ClassDoc[] var1, String var2, String var3, String[] var4, Content var5);

    public void addPackageDescription(Content var1);

    public void addPackageTags(Content var1);

    public void addPackageFooter(Content var1);

    public void printDocument(Content var1) throws IOException;

    public void close() throws IOException;
}

