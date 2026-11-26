/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Doc;
import com.sun.javadoc.DocErrorReporter;
import com.sun.javadoc.PackageDoc;

public interface RootDoc
extends Doc,
DocErrorReporter {
    public String[][] options();

    public PackageDoc[] specifiedPackages();

    public ClassDoc[] specifiedClasses();

    public ClassDoc[] classes();

    public PackageDoc packageNamed(String var1);

    public ClassDoc classNamed(String var1);
}

