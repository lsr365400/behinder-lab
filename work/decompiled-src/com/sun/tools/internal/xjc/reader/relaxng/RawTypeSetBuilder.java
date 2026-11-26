/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.relaxng;

import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CElementPropertyInfo;
import com.sun.tools.internal.xjc.model.CReferencePropertyInfo;
import com.sun.tools.internal.xjc.model.CTypeInfo;
import com.sun.tools.internal.xjc.model.CTypeRef;
import com.sun.tools.internal.xjc.model.Multiplicity;
import com.sun.tools.internal.xjc.reader.RawTypeSet;
import com.sun.tools.internal.xjc.reader.relaxng.RELAXNGCompiler;
import com.sun.xml.internal.bind.v2.model.core.ID;
import com.sun.xml.internal.rngom.digested.DAttributePattern;
import com.sun.xml.internal.rngom.digested.DElementPattern;
import com.sun.xml.internal.rngom.digested.DOneOrMorePattern;
import com.sun.xml.internal.rngom.digested.DPattern;
import com.sun.xml.internal.rngom.digested.DPatternWalker;
import com.sun.xml.internal.rngom.digested.DZeroOrMorePattern;
import java.util.HashSet;
import java.util.Set;

public final class RawTypeSetBuilder
extends DPatternWalker {
    private Multiplicity mul;
    private final Set<RawTypeSet.Ref> refs = new HashSet<RawTypeSet.Ref>();
    private final RELAXNGCompiler compiler;

    public static RawTypeSet build(RELAXNGCompiler compiler2, DPattern contentModel, Multiplicity mul) {
        RawTypeSetBuilder builder = new RawTypeSetBuilder(compiler2, mul);
        contentModel.accept(builder);
        return builder.create();
    }

    public RawTypeSetBuilder(RELAXNGCompiler compiler2, Multiplicity mul) {
        this.mul = mul;
        this.compiler = compiler2;
    }

    private RawTypeSet create() {
        return new RawTypeSet(this.refs, this.mul);
    }

    @Override
    public Void onAttribute(DAttributePattern p) {
        return null;
    }

    @Override
    public Void onElement(DElementPattern p) {
        CTypeInfo[] tis = this.compiler.classes.get(p);
        if (tis != null) {
            for (CTypeInfo ti : tis) {
                this.refs.add(new CClassInfoRef((CClassInfo)ti));
            }
        } else assert (false);
        return null;
    }

    @Override
    public Void onZeroOrMore(DZeroOrMorePattern p) {
        this.mul = this.mul.makeRepeated();
        return super.onZeroOrMore(p);
    }

    @Override
    public Void onOneOrMore(DOneOrMorePattern p) {
        this.mul = this.mul.makeRepeated();
        return super.onOneOrMore(p);
    }

    private static final class CClassInfoRef
    extends RawTypeSet.Ref {
        private final CClassInfo ci;

        CClassInfoRef(CClassInfo ci) {
            this.ci = ci;
            assert (ci.isElement());
        }

        @Override
        protected ID id() {
            return ID.NONE;
        }

        @Override
        protected boolean isListOfValues() {
            return false;
        }

        @Override
        protected RawTypeSet.Mode canBeType(RawTypeSet parent) {
            return RawTypeSet.Mode.SHOULD_BE_TYPEREF;
        }

        @Override
        protected void toElementRef(CReferencePropertyInfo prop) {
            prop.getElements().add(this.ci);
        }

        @Override
        protected CTypeRef toTypeRef(CElementPropertyInfo ep) {
            return new CTypeRef(this.ci, this.ci.getElementName(), this.ci.getTypeName(), false, null);
        }
    }
}

