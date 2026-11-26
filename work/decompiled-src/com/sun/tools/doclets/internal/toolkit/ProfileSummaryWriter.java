/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.PackageDoc;
import com.sun.tools.doclets.internal.toolkit.Content;
import java.io.IOException;

public interface ProfileSummaryWriter {
    public Content getProfileHeader(String var1);

    public Content getContentHeader();

    public Content getSummaryHeader();

    public Content getSummaryTree(Content var1);

    public Content getPackageSummaryHeader(PackageDoc var1);

    public Content getPackageSummaryTree(Content var1);

    public void addClassesSummary(ClassDoc[] var1, String var2, String var3, String[] var4, Content var5);

    public void addProfileFooter(Content var1);

    public void printDocument(Content var1) throws IOException;

    public void close() throws IOException;
}

