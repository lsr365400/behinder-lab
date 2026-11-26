/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.FieldDoc;
import com.sun.javadoc.MethodDoc;
import com.sun.javadoc.SerialFieldTag;
import com.sun.tools.doclets.internal.toolkit.Content;
import java.io.IOException;

public interface SerializedFormWriter {
    public Content getHeader(String var1);

    public Content getSerializedSummariesHeader();

    public Content getPackageSerializedHeader();

    public Content getPackageHeader(String var1);

    public Content getClassSerializedHeader();

    public Content getClassHeader(ClassDoc var1);

    public Content getSerialUIDInfoHeader();

    public void addSerialUIDInfo(String var1, String var2, Content var3);

    public Content getClassContentHeader();

    public SerialFieldWriter getSerialFieldWriter(ClassDoc var1);

    public SerialMethodWriter getSerialMethodWriter(ClassDoc var1);

    public void close() throws IOException;

    public Content getSerializedContent(Content var1);

    public void addFooter(Content var1);

    public void printDocument(Content var1) throws IOException;

    public static interface SerialFieldWriter {
        public Content getSerializableFieldsHeader();

        public Content getFieldsContentHeader(boolean var1);

        public Content getSerializableFields(String var1, Content var2);

        public void addMemberDeprecatedInfo(FieldDoc var1, Content var2);

        public void addMemberDescription(FieldDoc var1, Content var2);

        public void addMemberDescription(SerialFieldTag var1, Content var2);

        public void addMemberTags(FieldDoc var1, Content var2);

        public void addMemberHeader(ClassDoc var1, String var2, String var3, String var4, Content var5);

        public boolean shouldPrintOverview(FieldDoc var1);
    }

    public static interface SerialMethodWriter {
        public Content getSerializableMethodsHeader();

        public Content getMethodsContentHeader(boolean var1);

        public Content getSerializableMethods(String var1, Content var2);

        public Content getNoCustomizationMsg(String var1);

        public void addMemberHeader(MethodDoc var1, Content var2);

        public void addDeprecatedMemberInfo(MethodDoc var1, Content var2);

        public void addMemberDescription(MethodDoc var1, Content var2);

        public void addMemberTags(MethodDoc var1, Content var2);
    }
}

