/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.FieldDoc;
import com.sun.tools.doclets.internal.toolkit.Content;
import java.io.IOException;

public interface EnumConstantWriter {
    public Content getEnumConstantsDetailsTreeHeader(ClassDoc var1, Content var2);

    public Content getEnumConstantsTreeHeader(FieldDoc var1, Content var2);

    public Content getSignature(FieldDoc var1);

    public void addDeprecated(FieldDoc var1, Content var2);

    public void addComments(FieldDoc var1, Content var2);

    public void addTags(FieldDoc var1, Content var2);

    public Content getEnumConstantsDetails(Content var1);

    public Content getEnumConstants(Content var1, boolean var2);

    public void close() throws IOException;
}

