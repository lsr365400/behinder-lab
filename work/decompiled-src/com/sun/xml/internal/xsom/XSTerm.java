/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.visitor.XSTermFunction;
import com.sun.xml.internal.xsom.visitor.XSTermFunctionWithParam;
import com.sun.xml.internal.xsom.visitor.XSTermVisitor;

public interface XSTerm
extends XSComponent {
    public void visit(XSTermVisitor var1);

    public <T> T apply(XSTermFunction<T> var1);

    public <T, P> T apply(XSTermFunctionWithParam<T, P> var1, P var2);

    public boolean isWildcard();

    public boolean isModelGroupDecl();

    public boolean isModelGroup();

    public boolean isElementDecl();

    public XSWildcard asWildcard();

    public XSModelGroupDecl asModelGroupDecl();

    public XSModelGroup asModelGroup();

    public XSElementDecl asElementDecl();
}

