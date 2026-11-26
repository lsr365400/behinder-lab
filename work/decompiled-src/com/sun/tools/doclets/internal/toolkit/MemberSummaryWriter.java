/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.Tag;
import com.sun.tools.doclets.internal.toolkit.Content;
import java.io.IOException;
import java.util.List;

public interface MemberSummaryWriter {
    public Content getMemberSummaryHeader(ClassDoc var1, Content var2);

    public Content getSummaryTableTree(ClassDoc var1, List<Content> var2);

    public void addMemberSummary(ClassDoc var1, ProgramElementDoc var2, Tag[] var3, List<Content> var4, int var5);

    public Content getInheritedSummaryHeader(ClassDoc var1);

    public void addInheritedMemberSummary(ClassDoc var1, ProgramElementDoc var2, boolean var3, boolean var4, Content var5);

    public Content getInheritedSummaryLinksTree();

    public Content getMemberTree(Content var1);

    public void close() throws IOException;
}

