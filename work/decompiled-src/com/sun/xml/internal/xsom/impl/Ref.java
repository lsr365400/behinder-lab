/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSTerm;
import com.sun.xml.internal.xsom.XSType;

public abstract class Ref {

    public static interface AttGroup {
        public XSAttGroupDecl get();
    }

    public static interface Attribute {
        public XSAttributeDecl getAttribute();
    }

    public static interface ComplexType
    extends Type {
        @Override
        public XSComplexType getType();
    }

    public static interface ContentType {
        public XSContentType getContentType();
    }

    public static interface Element
    extends Term {
        public XSElementDecl get();
    }

    public static interface IdentityConstraint {
        public XSIdentityConstraint get();
    }

    public static interface SimpleType
    extends Type {
        @Override
        public XSSimpleType getType();
    }

    public static interface Term {
        public XSTerm getTerm();
    }

    public static interface Type {
        public XSType getType();
    }
}

