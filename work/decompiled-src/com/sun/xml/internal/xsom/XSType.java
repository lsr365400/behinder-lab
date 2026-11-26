/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSDeclaration;
import com.sun.xml.internal.xsom.XSSimpleType;

public interface XSType
extends XSDeclaration {
    public static final int EXTENSION = 1;
    public static final int RESTRICTION = 2;
    public static final int SUBSTITUTION = 4;

    public XSType getBaseType();

    public int getDerivationMethod();

    public boolean isSimpleType();

    public boolean isComplexType();

    public XSType[] listSubstitutables();

    public XSType getRedefinedBy();

    public int getRedefinedCount();

    public XSSimpleType asSimpleType();

    public XSComplexType asComplexType();

    public boolean isDerivedFrom(XSType var1);
}

