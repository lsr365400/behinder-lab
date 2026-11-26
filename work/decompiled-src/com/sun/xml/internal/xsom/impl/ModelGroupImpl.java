/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSTerm;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ComponentImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.ModelGroupDeclImpl;
import com.sun.xml.internal.xsom.impl.ParticleImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSTermFunction;
import com.sun.xml.internal.xsom.visitor.XSTermFunctionWithParam;
import com.sun.xml.internal.xsom.visitor.XSTermVisitor;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import java.util.Arrays;
import java.util.Iterator;
import org.xml.sax.Locator;

public class ModelGroupImpl
extends ComponentImpl
implements XSModelGroup,
Ref.Term {
    private final ParticleImpl[] children;
    private final XSModelGroup.Compositor compositor;

    public ModelGroupImpl(SchemaDocumentImpl owner, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, XSModelGroup.Compositor _compositor, ParticleImpl[] _children) {
        super(owner, _annon, _loc, _fa);
        this.compositor = _compositor;
        this.children = _children;
        if (this.compositor == null) {
            throw new IllegalArgumentException();
        }
        for (int i = this.children.length - 1; i >= 0; --i) {
            if (this.children[i] != null) continue;
            throw new IllegalArgumentException();
        }
    }

    @Override
    public ParticleImpl getChild(int idx) {
        return this.children[idx];
    }

    @Override
    public int getSize() {
        return this.children.length;
    }

    public ParticleImpl[] getChildren() {
        return this.children;
    }

    @Override
    public XSModelGroup.Compositor getCompositor() {
        return this.compositor;
    }

    public void redefine(ModelGroupDeclImpl oldMG) {
        for (ParticleImpl p : this.children) {
            p.redefine(oldMG);
        }
    }

    @Override
    public Iterator<XSParticle> iterator() {
        return Arrays.asList((XSParticle[])this.children).iterator();
    }

    @Override
    public boolean isWildcard() {
        return false;
    }

    @Override
    public boolean isModelGroupDecl() {
        return false;
    }

    @Override
    public boolean isModelGroup() {
        return true;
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
        return null;
    }

    @Override
    public XSModelGroup asModelGroup() {
        return this;
    }

    @Override
    public XSElementDecl asElementDecl() {
        return null;
    }

    @Override
    public void visit(XSVisitor visitor) {
        visitor.modelGroup(this);
    }

    @Override
    public void visit(XSTermVisitor visitor) {
        visitor.modelGroup(this);
    }

    public Object apply(XSTermFunction function) {
        return function.modelGroup(this);
    }

    @Override
    public <T, P> T apply(XSTermFunctionWithParam<T, P> function, P param) {
        return function.modelGroup(this, param);
    }

    public Object apply(XSFunction function) {
        return function.modelGroup(this);
    }

    @Override
    public XSTerm getTerm() {
        return this;
    }
}

