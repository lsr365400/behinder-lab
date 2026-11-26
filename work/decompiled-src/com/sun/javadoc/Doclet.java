/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.DocErrorReporter;
import com.sun.javadoc.LanguageVersion;
import com.sun.javadoc.RootDoc;

public abstract class Doclet {
    public static boolean start(RootDoc rootDoc) {
        return true;
    }

    public static int optionLength(String string) {
        return 0;
    }

    public static boolean validOptions(String[][] stringArray, DocErrorReporter docErrorReporter) {
        return true;
    }

    public static LanguageVersion languageVersion() {
        return LanguageVersion.JAVA_1_1;
    }
}

