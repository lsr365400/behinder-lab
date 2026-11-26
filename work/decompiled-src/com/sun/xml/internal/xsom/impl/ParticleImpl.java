/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSTerm;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ComponentImpl;
import com.sun.xml.internal.xsom.impl.ContentTypeImpl;
import com.sun.xml.internal.xsom.impl.ModelGroupDeclImpl;
import com.sun.xml.internal.xsom.impl.ModelGroupImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.parser.DelayedRef;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSContentTypeFunction;
import com.sun.xml.internal.xsom.visitor.XSContentTypeVisitor;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import java.math.BigInteger;
import java.util.List;
import org.xml.sax.Locator;

public class ParticleImpl
extends ComponentImpl
implements XSParticle,
ContentTypeImpl {
    private Ref.Term term;
    private BigInteger maxOccurs;
    private BigInteger minOccurs;

    public ParticleImpl(SchemaDocumentImpl owner, AnnotationImpl _ann, Ref.Term _term, Locator _loc, BigInteger _maxOccurs, BigInteger _minOccurs) {
        super(owner, _ann, _loc, null);
        this.term = _term;
        this.maxOccurs = _maxOccurs;
        this.minOccurs = _minOccurs;
    }

    public ParticleImpl(SchemaDocumentImpl owner, AnnotationImpl _ann, Ref.Term _term, Locator _loc, int _maxOccurs, int _minOccurs) {
        super(owner, _ann, _loc, null);
        this.term = _term;
        this.maxOccurs = BigInteger.valueOf(_maxOccurs);
        this.minOccurs = BigInteger.valueOf(_minOccurs);
    }

    public ParticleImpl(SchemaDocumentImpl owner, AnnotationImpl _ann, Ref.Term _term, Locator _loc) {
        this(owner, _ann, _term, _loc, 1, 1);
    }

    @Override
    public XSTerm getTerm() {
        return this.term.getTerm();
    }

    @Override
    public BigInteger getMaxOccurs() {
        return this.maxOccurs;
    }

    @Override
    public boolean isRepeated() {
        return !this.maxOccurs.equals(BigInteger.ZERO) && !this.maxOccurs.equals(BigInteger.ONE);
    }

    @Override
    public BigInteger getMinOccurs() {
        return this.minOccurs;
    }

    public void redefine(ModelGroupDeclImpl oldMG) {
        if (this.term instanceof ModelGroupImpl) {
            ((ModelGroupImpl)this.term).redefine(oldMG);
            return;
        }
        if (this.term instanceof DelayedRef.ModelGroup) {
            ((DelayedRef)((Object)this.term)).redefine(oldMG);
        }
    }

    @Override
    public XSSimpleType asSimpleType() {
        return null;
    }

    @Override
    public XSParticle asParticle() {
        return this;
    }

    @Override
    public XSContentType asEmpty() {
        return null;
    }

    public final Object apply(XSFunction function) {
        return function.particle(this);
    }

    public final Object apply(XSContentTypeFunction function) {
        return function.particle(this);
    }

    @Override
    public final void visit(XSVisitor visitor) {
        visitor.particle(this);
    }

    @Override
    public final void visit(XSContentTypeVisitor visitor) {
        visitor.particle(this);
    }

    @Override
    public XSContentType getContentType() {
        return this;
    }

    public List getForeignAttributes() {
        return this.getTerm().getForeignAttributes();
    }
}

