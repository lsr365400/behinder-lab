/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.ClassFile;

public interface Dependency {
    public Location getOrigin();

    public Location getTarget();

    public static interface Filter {
        public boolean accepts(Dependency var1);
    }

    public static interface Finder {
        public Iterable<? extends Dependency> findDependencies(ClassFile var1);
    }

    public static interface Location {
        public String getName();

        public String getClassName();

        public String getPackageName();
    }
}

