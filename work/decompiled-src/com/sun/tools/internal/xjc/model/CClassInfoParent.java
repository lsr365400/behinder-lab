/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.codemodel.internal.JPackage;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CElementInfo;

public interface CClassInfoParent {
    public String fullName();

    public <T> T accept(Visitor<T> var1);

    public JPackage getOwnerPackage();

    public static final class Package
    implements CClassInfoParent {
        public final JPackage pkg;

        public Package(JPackage pkg) {
            this.pkg = pkg;
        }

        @Override
        public String fullName() {
            return this.pkg.name();
        }

        @Override
        public <T> T accept(Visitor<T> visitor) {
            return visitor.onPackage(this.pkg);
        }

        @Override
        public JPackage getOwnerPackage() {
            return this.pkg;
        }
    }

    public static interface Visitor<T> {
        public T onBean(CClassInfo var1);

        public T onPackage(JPackage var1);

        public T onElement(CElementInfo var1);
    }
}

