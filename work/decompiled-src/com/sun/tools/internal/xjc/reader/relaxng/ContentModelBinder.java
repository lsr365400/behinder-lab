/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.relaxng;

import com.sun.tools.internal.xjc.model.CAttributePropertyInfo;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CElementPropertyInfo;
import com.sun.tools.internal.xjc.model.CReferencePropertyInfo;
import com.sun.tools.internal.xjc.model.Multiplicity;
import com.sun.tools.internal.xjc.reader.RawTypeSet;
import com.sun.tools.internal.xjc.reader.relaxng.RELAXNGCompiler;
import com.sun.tools.internal.xjc.reader.relaxng.RawTypeSetBuilder;
import com.sun.xml.internal.bind.v2.model.core.ID;
import com.sun.xml.internal.rngom.digested.DAttributePattern;
import com.sun.xml.internal.rngom.digested.DChoicePattern;
import com.sun.xml.internal.rngom.digested.DMixedPattern;
import com.sun.xml.internal.rngom.digested.DOneOrMorePattern;
import com.sun.xml.internal.rngom.digested.DOptionalPattern;
import com.sun.xml.internal.rngom.digested.DPattern;
import com.sun.xml.internal.rngom.digested.DPatternWalker;
import com.sun.xml.internal.rngom.digested.DZeroOrMorePattern;
import javax.xml.namespace.QName;

final class ContentModelBinder
extends DPatternWalker {
    private final RELAXNGCompiler compiler;
    private final CClassInfo clazz;
    private boolean insideOptional = false;
    private int iota = 1;

    public ContentModelBinder(RELAXNGCompiler compiler2, CClassInfo clazz) {
        this.compiler = compiler2;
        this.clazz = clazz;
    }

    @Override
    public Void onMixed(DMixedPattern p) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Void onChoice(DChoicePattern p) {
        boolean old = this.insideOptional;
        this.insideOptional = true;
        super.onChoice(p);
        this.insideOptional = old;
        return null;
    }

    @Override
    public Void onOptional(DOptionalPattern p) {
        boolean old = this.insideOptional;
        this.insideOptional = true;
        super.onOptional(p);
        this.insideOptional = old;
        return null;
    }

    @Override
    public Void onZeroOrMore(DZeroOrMorePattern p) {
        return this.onRepeated(p, true);
    }

    @Override
    public Void onOneOrMore(DOneOrMorePattern p) {
        return this.onRepeated(p, this.insideOptional);
    }

    private Void onRepeated(DPattern p, boolean optional) {
        RawTypeSet rts = RawTypeSetBuilder.build(this.compiler, p, optional ? Multiplicity.STAR : Multiplicity.PLUS);
        if (rts.canBeTypeRefs == RawTypeSet.Mode.SHOULD_BE_TYPEREF) {
            CElementPropertyInfo prop = new CElementPropertyInfo(this.calcName(p), CElementPropertyInfo.CollectionMode.REPEATED_ELEMENT, ID.NONE, null, null, null, p.getLocation(), !optional);
            rts.addTo(prop);
            this.clazz.addProperty(prop);
        } else {
            CReferencePropertyInfo prop = new CReferencePropertyInfo(this.calcName(p), true, !optional, false, null, null, p.getLocation(), false, false, false);
            rts.addTo(prop);
            this.clazz.addProperty(prop);
        }
        return null;
    }

    @Override
    public Void onAttribute(DAttributePattern p) {
        QName name = p.getName().listNames().iterator().next();
        CAttributePropertyInfo ap = new CAttributePropertyInfo(this.calcName(p), null, null, p.getLocation(), name, p.getChild().accept(this.compiler.typeUseBinder), null, !this.insideOptional);
        this.clazz.addProperty(ap);
        return null;
    }

    private String calcName(DPattern p) {
        return "field" + this.iota++;
    }
}

