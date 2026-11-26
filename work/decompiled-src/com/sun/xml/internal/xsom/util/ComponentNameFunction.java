/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.util;

import com.sun.xml.internal.xsom.XSAnnotation;
import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSNotation;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSSchema;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.XSXPath;
import com.sun.xml.internal.xsom.util.NameGetter;
import com.sun.xml.internal.xsom.visitor.XSFunction;

public class ComponentNameFunction
implements XSFunction<String> {
    private NameGetter nameGetter = new NameGetter(null);

    @Override
    public String annotation(XSAnnotation ann) {
        return this.nameGetter.annotation(ann);
    }

    @Override
    public String attGroupDecl(XSAttGroupDecl decl) {
        String name = decl.getName();
        if (name == null) {
            name = "";
        }
        return name + " " + this.nameGetter.attGroupDecl(decl);
    }

    @Override
    public String attributeDecl(XSAttributeDecl decl) {
        String name = decl.getName();
        if (name == null) {
            name = "";
        }
        return name + " " + this.nameGetter.attributeDecl(decl);
    }

    @Override
    public String attributeUse(XSAttributeUse use) {
        return this.nameGetter.attributeUse(use);
    }

    @Override
    public String complexType(XSComplexType type) {
        String name = type.getName();
        if (name == null) {
            name = "anonymous";
        }
        return name + " " + this.nameGetter.complexType(type);
    }

    @Override
    public String schema(XSSchema schema) {
        return this.nameGetter.schema(schema) + " \"" + schema.getTargetNamespace() + "\"";
    }

    @Override
    public String facet(XSFacet facet2) {
        String name = facet2.getName();
        if (name == null) {
            name = "";
        }
        return name + " " + this.nameGetter.facet(facet2);
    }

    @Override
    public String notation(XSNotation notation2) {
        String name = notation2.getName();
        if (name == null) {
            name = "";
        }
        return name + " " + this.nameGetter.notation(notation2);
    }

    @Override
    public String simpleType(XSSimpleType simpleType2) {
        String name = simpleType2.getName();
        if (name == null) {
            name = "anonymous";
        }
        return name + " " + this.nameGetter.simpleType(simpleType2);
    }

    @Override
    public String particle(XSParticle particle2) {
        return this.nameGetter.particle(particle2);
    }

    @Override
    public String empty(XSContentType empty) {
        return this.nameGetter.empty(empty);
    }

    @Override
    public String wildcard(XSWildcard wc) {
        return this.nameGetter.wildcard(wc);
    }

    @Override
    public String modelGroupDecl(XSModelGroupDecl decl) {
        String name = decl.getName();
        if (name == null) {
            name = "";
        }
        return name + " " + this.nameGetter.modelGroupDecl(decl);
    }

    @Override
    public String modelGroup(XSModelGroup group2) {
        return this.nameGetter.modelGroup(group2);
    }

    @Override
    public String elementDecl(XSElementDecl decl) {
        String name = decl.getName();
        if (name == null) {
            name = "";
        }
        return name + " " + this.nameGetter.elementDecl(decl);
    }

    @Override
    public String identityConstraint(XSIdentityConstraint decl) {
        return decl.getName() + " " + this.nameGetter.identityConstraint(decl);
    }

    @Override
    public String xpath(XSXPath xpath2) {
        return this.nameGetter.xpath(xpath2);
    }
}

