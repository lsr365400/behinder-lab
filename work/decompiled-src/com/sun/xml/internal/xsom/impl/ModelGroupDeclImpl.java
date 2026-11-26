/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSTerm;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.DeclarationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.ModelGroupImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSTermFunction;
import com.sun.xml.internal.xsom.visitor.XSTermFunctionWithParam;
import com.sun.xml.internal.xsom.visitor.XSTermVisitor;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import org.xml.sax.Locator;

public class ModelGroupDeclImpl
extends DeclarationImpl
implements XSModelGroupDecl,
Ref.Term {
    private final ModelGroupImpl modelGroup;

    public ModelGroupDeclImpl(SchemaDocumentImpl owner, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, String _targetNamespace, String _name, ModelGroupImpl _modelGroup) {
        super(owner, _annon, _loc, _fa, _targetNamespace, _name, false);
        this.modelGroup = _modelGroup;
        if (this.modelGroup == null) {
            throw new IllegalArgumentException();
        }
    }

    @Override
    public XSModelGroup getModelGroup() {
        return this.modelGroup;
    }

    public void redefine(ModelGroupDeclImpl oldMG) {
        this.modelGroup.redefine(oldMG);
    }

    @Override
    public void visit(XSVisitor visitor) {
        visitor.modelGroupDecl(this);
    }

    @Override
    public void visit(XSTermVisitor visitor) {
        visitor.modelGroupDecl(this);
    }

    public Object apply(XSTermFunction function) {
        return function.modelGroupDecl(this);
    }

    @Override
    public <T, P> T apply(XSTermFunctionWithParam<T, P> function, P param) {
        return function.modelGroupDecl(this, param);
    }

    public Object apply(XSFunction function) {
        return function.modelGroupDecl(this);
    }

    @Override
    public boolean isWildcard() {
        return false;
    }

    @Override
    public boolean isModelGroupDecl() {
        return true;
    }

    @Override
    public boolean isModelGroup() {
        return false;
    }

    @Override
    public boolean isElementDecl() {
        return false;
    }

    @Override
    public XSWildcard asWildcard() {
        return null;
    }

    @Override
    public XSModelGroupDecl asModelGroupDecl() {
        return this;
    }

    @Override
    public XSModelGroup asModelGroup() {
        return null;
    }

    @Override
    public XSElementDecl asElementDecl() {
        return null;
    }

    @Override
    public XSTerm getTerm() {
        return this;
    }
}

