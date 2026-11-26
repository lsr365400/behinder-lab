/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.visitor;

import com.sun.xml.internal.xsom.XSAnnotation;
import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSNotation;
import com.sun.xml.internal.xsom.XSSchema;
import com.sun.xml.internal.xsom.XSXPath;
import com.sun.xml.internal.xsom.visitor.XSContentTypeVisitor;
import com.sun.xml.internal.xsom.visitor.XSTermVisitor;

public interface XSVisitor
extends XSTermVisitor,
XSContentTypeVisitor {
    public void annotation(XSAnnotation var1);

    public void attGroupDecl(XSAttGroupDecl var1);

    public void attributeDecl(XSAttributeDecl var1);

    public void attributeUse(XSAttributeUse var1);

    public void complexType(XSComplexType var1);

    public void schema(XSSchema var1);

    public void facet(XSFacet var1);

    public void notation(XSNotation var1);

    public void identityConstraint(XSIdentityConstraint var1);

    public void xpath(XSXPath var1);
}

