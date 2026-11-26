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
import com.sun.xml.internal.xsom.visitor.XSContentTypeFunction;
import com.sun.xml.internal.xsom.visitor.XSTermFunction;

public interface XSFunction<T>
extends XSContentTypeFunction<T>,
XSTermFunction<T> {
    public T annotation(XSAnnotation var1);

    public T attGroupDecl(XSAttGroupDecl var1);

    public T attributeDecl(XSAttributeDecl var1);

    public T attributeUse(XSAttributeUse var1);

    public T complexType(XSComplexType var1);

    public T schema(XSSchema var1);

    public T facet(XSFacet var1);

    public T notation(XSNotation var1);

    public T identityConstraint(XSIdentityConstraint var1);

    public T xpath(XSXPath var1);
}

