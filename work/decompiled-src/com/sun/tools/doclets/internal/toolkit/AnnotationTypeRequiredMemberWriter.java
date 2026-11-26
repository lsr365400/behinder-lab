/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.MemberDoc;
import com.sun.tools.doclets.internal.toolkit.Content;
import java.io.IOException;

public interface AnnotationTypeRequiredMemberWriter {
    public Content getMemberTreeHeader();

    public void addAnnotationDetailsMarker(Content var1);

    public void addAnnotationDetailsTreeHeader(ClassDoc var1, Content var2);

    public Content getAnnotationDocTreeHeader(MemberDoc var1, Content var2);

    public Content getAnnotationDetails(Content var1);

    public Content getAnnotationDoc(Content var1, boolean var2);

    public Content getSignature(MemberDoc var1);

    public void addDeprecated(MemberDoc var1, Content var2);

    public void addComments(MemberDoc var1, Content var2);

    public void addTags(MemberDoc var1, Content var2);

    public void close() throws IOException;
}

