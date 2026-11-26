/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.codemodel.internal.JPackage;
import com.sun.tools.internal.xjc.api.ClassNameAllocator;
import com.sun.tools.internal.xjc.model.CClassInfoParent;

final class ClassNameAllocatorWrapper
implements ClassNameAllocator {
    private final ClassNameAllocator core;

    ClassNameAllocatorWrapper(ClassNameAllocator core) {
        if (core == null) {
            core = new ClassNameAllocator(){

                @Override
                public String assignClassName(String packageName, String className) {
                    return className;
                }
            };
        }
        this.core = core;
    }

    @Override
    public String assignClassName(String packageName, String className) {
        return this.core.assignClassName(packageName, className);
    }

    public String assignClassName(JPackage pkg, String className) {
        return this.core.assignClassName(pkg.name(), className);
    }

    public String assignClassName(CClassInfoParent parent, String className) {
        if (parent instanceof CClassInfoParent.Package) {
            CClassInfoParent.Package p = (CClassInfoParent.Package)parent;
            return this.assignClassName(p.pkg, className);
        }
        return className;
    }
}

