/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.standard;

import com.sun.javadoc.DocErrorReporter;
import com.sun.javadoc.LanguageVersion;
import com.sun.javadoc.RootDoc;
import com.sun.tools.doclets.formats.html.HtmlDoclet;

public class Standard {
    public static int optionLength(String string) {
        return HtmlDoclet.optionLength(string);
    }

    public static boolean start(RootDoc rootDoc) {
        return HtmlDoclet.start(rootDoc);
    }

    public static boolean validOptions(String[][] stringArray, DocErrorReporter docErrorReporter) {
        return HtmlDoclet.validOptions(stringArray, docErrorReporter);
    }

    public static LanguageVersion languageVersion() {
        return HtmlDoclet.languageVersion();
    }
}

