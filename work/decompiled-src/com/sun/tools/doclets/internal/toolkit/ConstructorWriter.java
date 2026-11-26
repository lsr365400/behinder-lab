/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ConstructorDoc;
import com.sun.tools.doclets.internal.toolkit.Content;
import java.io.IOException;

public interface ConstructorWriter {
    public Content getConstructorDetailsTreeHeader(ClassDoc var1, Content var2);

    public Content getConstructorDocTreeHeader(ConstructorDoc var1, Content var2);

    public Content getSignature(ConstructorDoc var1);

    public void addDeprecated(ConstructorDoc var1, Content var2);

    public void addComments(ConstructorDoc var1, Content var2);

    public void addTags(ConstructorDoc var1, Content var2);

    public Content getConstructorDetails(Content var1);

    public Content getConstructorDoc(Content var1, boolean var2);

    public void setFoundNonPubConstructor(boolean var1);

    public void close() throws IOException;
}

