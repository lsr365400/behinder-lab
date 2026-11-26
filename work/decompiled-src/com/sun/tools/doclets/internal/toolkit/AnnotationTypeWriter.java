/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.javadoc.AnnotationTypeDoc;
import com.sun.tools.doclets.internal.toolkit.Content;
import java.io.IOException;

public interface AnnotationTypeWriter {
    public Content getHeader(String var1);

    public Content getAnnotationContentHeader();

    public Content getAnnotationInfoTreeHeader();

    public Content getAnnotationInfo(Content var1);

    public void addAnnotationTypeSignature(String var1, Content var2);

    public void addAnnotationTypeDescription(Content var1);

    public void addAnnotationTypeTagInfo(Content var1);

    public void addAnnotationTypeDeprecationInfo(Content var1);

    public Content getMemberTreeHeader();

    public Content getMemberTree(Content var1);

    public Content getMemberSummaryTree(Content var1);

    public Content getMemberDetailsTree(Content var1);

    public void addFooter(Content var1);

    public void printDocument(Content var1) throws IOException;

    public void close() throws IOException;

    public AnnotationTypeDoc getAnnotationTypeDoc();
}

