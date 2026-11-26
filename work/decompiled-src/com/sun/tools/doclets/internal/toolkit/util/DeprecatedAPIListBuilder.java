/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.util;

import com.sun.javadoc.AnnotationTypeDoc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Doc;
import com.sun.javadoc.MemberDoc;
import com.sun.javadoc.PackageDoc;
import com.sun.tools.doclets.internal.toolkit.Configuration;
import com.sun.tools.doclets.internal.toolkit.util.Util;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DeprecatedAPIListBuilder {
    public static final int NUM_TYPES = 12;
    public static final int PACKAGE = 0;
    public static final int INTERFACE = 1;
    public static final int CLASS = 2;
    public static final int ENUM = 3;
    public static final int EXCEPTION = 4;
    public static final int ERROR = 5;
    public static final int ANNOTATION_TYPE = 6;
    public static final int FIELD = 7;
    public static final int METHOD = 8;
    public static final int CONSTRUCTOR = 9;
    public static final int ENUM_CONSTANT = 10;
    public static final int ANNOTATION_TYPE_MEMBER = 11;
    private List<List<Doc>> deprecatedLists = new ArrayList<List<Doc>>();

    public DeprecatedAPIListBuilder(Configuration configuration) {
        for (int i = 0; i < 12; ++i) {
            this.deprecatedLists.add(i, new ArrayList());
        }
        this.buildDeprecatedAPIInfo(configuration);
    }

    private void buildDeprecatedAPIInfo(Configuration configuration) {
        PackageDoc[] packageDocArray = configuration.packages;
        for (int i = 0; i < packageDocArray.length; ++i) {
            PackageDoc packageDoc = packageDocArray[i];
            if (!Util.isDeprecated(packageDoc)) continue;
            this.getList(0).add(packageDoc);
        }
        ClassDoc[] classDocArray = configuration.root.classes();
        for (int i = 0; i < classDocArray.length; ++i) {
            ClassDoc classDoc = classDocArray[i];
            if (Util.isDeprecated(classDoc)) {
                if (classDoc.isOrdinaryClass()) {
                    this.getList(2).add(classDoc);
                } else if (classDoc.isInterface()) {
                    this.getList(1).add(classDoc);
                } else if (classDoc.isException()) {
                    this.getList(4).add(classDoc);
                } else if (classDoc.isEnum()) {
                    this.getList(3).add(classDoc);
                } else if (classDoc.isError()) {
                    this.getList(5).add(classDoc);
                } else if (classDoc.isAnnotationType()) {
                    this.getList(6).add(classDoc);
                }
            }
            this.composeDeprecatedList(this.getList(7), classDoc.fields());
            this.composeDeprecatedList(this.getList(8), classDoc.methods());
            this.composeDeprecatedList(this.getList(9), classDoc.constructors());
            if (classDoc.isEnum()) {
                this.composeDeprecatedList(this.getList(10), classDoc.enumConstants());
            }
            if (!classDoc.isAnnotationType()) continue;
            this.composeDeprecatedList(this.getList(11), ((AnnotationTypeDoc)classDoc).elements());
        }
        this.sortDeprecatedLists();
    }

    private void composeDeprecatedList(List<Doc> list, MemberDoc[] memberDocArray) {
        for (int i = 0; i < memberDocArray.length; ++i) {
            if (!Util.isDeprecated(memberDocArray[i])) continue;
            list.add(memberDocArray[i]);
        }
    }

    private void sortDeprecatedLists() {
        for (int i = 0; i < 12; ++i) {
            Collections.sort(this.getList(i));
        }
    }

    public List<Doc> getList(int n) {
        return this.deprecatedLists.get(n);
    }

    public boolean hasDocumentation(int n) {
        return this.deprecatedLists.get(n).size() > 0;
    }
}

