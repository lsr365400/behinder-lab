/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.ct;

import com.sun.tools.internal.xjc.reader.xmlschema.WildcardNameClassBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.CTBuilder;
import com.sun.xml.internal.rngom.nc.ChoiceNameClass;
import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.SimpleNameClass;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSDeclaration;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.visitor.XSTermFunction;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import javax.xml.namespace.QName;

abstract class AbstractExtendedComplexTypeBuilder
extends CTBuilder {
    protected final Map<XSComplexType, NameClass[]> characteristicNameClasses = new HashMap<XSComplexType, NameClass[]>();
    protected final XSTermFunction<NameClass> contentModelNameClassBuilder = new XSTermFunction<NameClass>(){

        @Override
        public NameClass wildcard(XSWildcard wc) {
            return WildcardNameClassBuilder.build(wc);
        }

        @Override
        public NameClass modelGroupDecl(XSModelGroupDecl decl) {
            return this.modelGroup(decl.getModelGroup());
        }

        @Override
        public NameClass modelGroup(XSModelGroup group2) {
            NameClass nc = NameClass.NULL;
            for (int i = 0; i < group2.getSize(); ++i) {
                nc = new ChoiceNameClass(nc, group2.getChild(i).getTerm().apply(this));
            }
            return nc;
        }

        @Override
        public NameClass elementDecl(XSElementDecl decl) {
            return AbstractExtendedComplexTypeBuilder.this.getNameClass(decl);
        }
    };

    AbstractExtendedComplexTypeBuilder() {
    }

    protected boolean checkCollision(NameClass anc, NameClass enc, XSComplexType type) {
        NameClass[] chnc = this.characteristicNameClasses.get(type);
        if (chnc == null) {
            chnc = new NameClass[2];
            chnc[0] = this.getNameClass(type.getContentType());
            NameClass nc = NameClass.NULL;
            Iterator<? extends XSAttributeUse> itr = type.iterateAttributeUses();
            while (itr.hasNext()) {
                anc = new ChoiceNameClass(anc, this.getNameClass(itr.next().getDecl()));
            }
            XSWildcard wc = type.getAttributeWildcard();
            if (wc != null) {
                nc = new ChoiceNameClass(nc, WildcardNameClassBuilder.build(wc));
            }
            chnc[1] = nc;
            this.characteristicNameClasses.put(type, chnc);
        }
        return chnc[0].hasOverlapWith(enc) || chnc[1].hasOverlapWith(anc);
    }

    protected XSComplexType getLastRestrictedType(XSComplexType t2) {
        if (t2.getBaseType() == this.schemas.getAnyType()) {
            return null;
        }
        if (t2.getDerivationMethod() == 2) {
            return t2;
        }
        XSComplexType baseType = t2.getBaseType().asComplexType();
        if (baseType != null) {
            return this.getLastRestrictedType(baseType);
        }
        return null;
    }

    protected boolean checkIfExtensionSafe(XSComplexType baseType, XSComplexType thisType) {
        XSComplexType lastType = this.getLastRestrictedType(baseType);
        if (lastType == null) {
            return true;
        }
        NameClass anc = NameClass.NULL;
        Iterator<? extends XSAttributeUse> itr = thisType.iterateDeclaredAttributeUses();
        while (itr.hasNext()) {
            anc = new ChoiceNameClass(anc, this.getNameClass(itr.next().getDecl()));
        }
        NameClass enc = this.getNameClass(thisType.getExplicitContent());
        while (lastType != lastType.getBaseType()) {
            if (this.checkCollision(anc, enc, lastType)) {
                return false;
            }
            if (lastType.getBaseType().isSimpleType()) {
                return true;
            }
            lastType = lastType.getBaseType().asComplexType();
        }
        return true;
    }

    private NameClass getNameClass(XSContentType t2) {
        if (t2 == null) {
            return NameClass.NULL;
        }
        XSParticle p = t2.asParticle();
        if (p == null) {
            return NameClass.NULL;
        }
        return p.getTerm().apply(this.contentModelNameClassBuilder);
    }

    private NameClass getNameClass(XSDeclaration decl) {
        return new SimpleNameClass(new QName(decl.getTargetNamespace(), decl.getName()));
    }
}

