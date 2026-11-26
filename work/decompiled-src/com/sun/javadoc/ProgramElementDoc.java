/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.AnnotationDesc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Doc;
import com.sun.javadoc.PackageDoc;

public interface ProgramElementDoc
extends Doc {
    public ClassDoc containingClass();

    public PackageDoc containingPackage();

    public String qualifiedName();

    public int modifierSpecifier();

    public String modifiers();

    public AnnotationDesc[] annotations();

    public boolean isPublic();

    public boolean isProtected();

    public boolean isPrivate();

    public boolean isPackagePrivate();

    public boolean isStatic();

    public boolean isFinal();
}

