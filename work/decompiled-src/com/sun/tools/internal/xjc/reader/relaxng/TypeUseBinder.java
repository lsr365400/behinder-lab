/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.relaxng;

import com.sun.tools.internal.xjc.model.CBuiltinLeafInfo;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.model.TypeUseFactory;
import com.sun.tools.internal.xjc.reader.relaxng.DatatypeLib;
import com.sun.tools.internal.xjc.reader.relaxng.RELAXNGCompiler;
import com.sun.xml.internal.rngom.digested.DAttributePattern;
import com.sun.xml.internal.rngom.digested.DChoicePattern;
import com.sun.xml.internal.rngom.digested.DContainerPattern;
import com.sun.xml.internal.rngom.digested.DDataPattern;
import com.sun.xml.internal.rngom.digested.DElementPattern;
import com.sun.xml.internal.rngom.digested.DEmptyPattern;
import com.sun.xml.internal.rngom.digested.DGrammarPattern;
import com.sun.xml.internal.rngom.digested.DGroupPattern;
import com.sun.xml.internal.rngom.digested.DInterleavePattern;
import com.sun.xml.internal.rngom.digested.DListPattern;
import com.sun.xml.internal.rngom.digested.DMixedPattern;
import com.sun.xml.internal.rngom.digested.DNotAllowedPattern;
import com.sun.xml.internal.rngom.digested.DOneOrMorePattern;
import com.sun.xml.internal.rngom.digested.DOptionalPattern;
import com.sun.xml.internal.rngom.digested.DPattern;
import com.sun.xml.internal.rngom.digested.DPatternVisitor;
import com.sun.xml.internal.rngom.digested.DRefPattern;
import com.sun.xml.internal.rngom.digested.DTextPattern;
import com.sun.xml.internal.rngom.digested.DValuePattern;
import com.sun.xml.internal.rngom.digested.DZeroOrMorePattern;

final class TypeUseBinder
implements DPatternVisitor<TypeUse> {
    private final RELAXNGCompiler compiler;

    public TypeUseBinder(RELAXNGCompiler compiler2) {
        this.compiler = compiler2;
    }

    @Override
    public TypeUse onGrammar(DGrammarPattern p) {
        return CBuiltinLeafInfo.STRING;
    }

    @Override
    public TypeUse onChoice(DChoicePattern p) {
        return CBuiltinLeafInfo.STRING;
    }

    @Override
    public TypeUse onData(DDataPattern p) {
        return this.onDataType(p.getDatatypeLibrary(), p.getType());
    }

    @Override
    public TypeUse onValue(DValuePattern p) {
        return this.onDataType(p.getDatatypeLibrary(), p.getType());
    }

    private TypeUse onDataType(String datatypeLibrary, String type) {
        TypeUse use;
        DatatypeLib lib = this.compiler.datatypes.get(datatypeLibrary);
        if (lib != null && (use = lib.get(type)) != null) {
            return use;
        }
        return CBuiltinLeafInfo.STRING;
    }

    @Override
    public TypeUse onInterleave(DInterleavePattern p) {
        return this.onContainer(p);
    }

    @Override
    public TypeUse onGroup(DGroupPattern p) {
        return this.onContainer(p);
    }

    private TypeUse onContainer(DContainerPattern p) {
        TypeUse t2 = null;
        for (DPattern child : p) {
            TypeUse s = child.accept(this);
            if (t2 != null && t2 != s) {
                return CBuiltinLeafInfo.STRING;
            }
            t2 = s;
        }
        return t2;
    }

    @Override
    public TypeUse onNotAllowed(DNotAllowedPattern p) {
        return this.error();
    }

    @Override
    public TypeUse onEmpty(DEmptyPattern p) {
        return CBuiltinLeafInfo.STRING;
    }

    @Override
    public TypeUse onList(DListPattern p) {
        return p.getChild().accept(this);
    }

    @Override
    public TypeUse onOneOrMore(DOneOrMorePattern p) {
        return TypeUseFactory.makeCollection(p.getChild().accept(this));
    }

    @Override
    public TypeUse onZeroOrMore(DZeroOrMorePattern p) {
        return TypeUseFactory.makeCollection(p.getChild().accept(this));
    }

    @Override
    public TypeUse onOptional(DOptionalPattern p) {
        return CBuiltinLeafInfo.STRING;
    }

    @Override
    public TypeUse onRef(DRefPattern p) {
        return p.getTarget().getPattern().accept(this);
    }

    @Override
    public TypeUse onText(DTextPattern p) {
        return CBuiltinLeafInfo.STRING;
    }

    @Override
    public TypeUse onAttribute(DAttributePattern p) {
        return this.error();
    }

    @Override
    public TypeUse onElement(DElementPattern p) {
        return this.error();
    }

    @Override
    public TypeUse onMixed(DMixedPattern p) {
        return this.error();
    }

    private TypeUse error() {
        throw new IllegalStateException();
    }
}

