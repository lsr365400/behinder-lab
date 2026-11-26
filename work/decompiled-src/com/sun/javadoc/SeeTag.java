/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.MemberDoc;
import com.sun.javadoc.PackageDoc;
import com.sun.javadoc.Tag;

public interface SeeTag
extends Tag {
    public String label();

    public PackageDoc referencedPackage();

    public String referencedClassName();

    public ClassDoc referencedClass();

    public String referencedMemberName();

    public MemberDoc referencedMember();
}

