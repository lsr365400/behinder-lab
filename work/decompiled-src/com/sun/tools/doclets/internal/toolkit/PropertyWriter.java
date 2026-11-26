/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.MethodDoc;
import com.sun.tools.doclets.internal.toolkit.Content;
import java.io.IOException;

public interface PropertyWriter {
    public Content getPropertyDetailsTreeHeader(ClassDoc var1, Content var2);

    public Content getPropertyDocTreeHeader(MethodDoc var1, Content var2);

    public Content getSignature(MethodDoc var1);

    public void addDeprecated(MethodDoc var1, Content var2);

    public void addComments(MethodDoc var1, Content var2);

    public void addTags(MethodDoc var1, Content var2);

    public Content getPropertyDetails(Content var1);

    public Content getPropertyDoc(Content var1, boolean var2);

    public void close() throws IOException;
}

