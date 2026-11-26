/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.FieldDoc;
import com.sun.javadoc.PackageDoc;
import com.sun.tools.doclets.internal.toolkit.Content;
import java.io.IOException;
import java.util.List;
import java.util.Set;

public interface ConstantsSummaryWriter {
    public void close() throws IOException;

    public Content getHeader();

    public Content getContentsHeader();

    public void addLinkToPackageContent(PackageDoc var1, String var2, Set<String> var3, Content var4);

    public Content getContentsList(Content var1);

    public Content getConstantSummaries();

    public void addPackageName(PackageDoc var1, String var2, Content var3);

    public Content getClassConstantHeader();

    public void addConstantMembers(ClassDoc var1, List<FieldDoc> var2, Content var3);

    public void addFooter(Content var1);

    public void printDocument(Content var1) throws IOException;
}

