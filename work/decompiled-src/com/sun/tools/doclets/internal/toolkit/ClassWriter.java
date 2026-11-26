/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.javadoc.ClassDoc;
import com.sun.tools.doclets.internal.toolkit.Content;
import java.io.IOException;

public interface ClassWriter {
    public Content getHeader(String var1);

    public Content getClassContentHeader();

    public void addClassTree(Content var1);

    public Content getClassInfoTreeHeader();

    public void addTypeParamInfo(Content var1);

    public void addSuperInterfacesInfo(Content var1);

    public void addImplementedInterfacesInfo(Content var1);

    public void addSubClassInfo(Content var1);

    public void addSubInterfacesInfo(Content var1);

    public void addInterfaceUsageInfo(Content var1);

    public void addFunctionalInterfaceInfo(Content var1);

    public void addNestedClassInfo(Content var1);

    public Content getClassInfo(Content var1);

    public void addClassDeprecationInfo(Content var1);

    public void addClassSignature(String var1, Content var2);

    public void addClassDescription(Content var1);

    public void addClassTagInfo(Content var1);

    public Content getMemberTreeHeader();

    public void addFooter(Content var1);

    public void printDocument(Content var1) throws IOException;

    public void close() throws IOException;

    public ClassDoc getClassDoc();

    public Content getMemberSummaryTree(Content var1);

    public Content getMemberDetailsTree(Content var1);
}

