/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.xml.internal.xsom.XSAnnotation;
import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSNotation;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSSchema;
import com.sun.xml.internal.xsom.XSSchemaSet;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.XSXPath;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class RefererFinder
implements XSVisitor {
    private final Set<Object> visited = new HashSet<Object>();
    private final Map<XSComponent, Set<XSComponent>> referers = new HashMap<XSComponent, Set<XSComponent>>();

    RefererFinder() {
    }

    public Set<XSComponent> getReferer(XSComponent src) {
        Set<XSComponent> r = this.referers.get(src);
        if (r == null) {
            return Collections.emptySet();
        }
        return r;
    }

    public void schemaSet(XSSchemaSet xss) {
        if (!this.visited.add(xss)) {
            return;
        }
        for (XSSchema xs : xss.getSchemas()) {
            this.schema(xs);
        }
    }

    @Override
    public void schema(XSSchema xs) {
        if (!this.visited.add(xs)) {
            return;
        }
        for (XSComplexType ct : xs.getComplexTypes().values()) {
            this.complexType(ct);
        }
        for (XSElementDecl e : xs.getElementDecls().values()) {
            this.elementDecl(e);
        }
    }

    @Override
    public void elementDecl(XSElementDecl e) {
        if (!this.visited.add(e)) {
            return;
        }
        this.refer(e, e.getType());
        e.getType().visit(this);
    }

    @Override
    public void complexType(XSComplexType ct) {
        if (!this.visited.add(ct)) {
            return;
        }
        this.refer(ct, ct.getBaseType());
        ct.getBaseType().visit(this);
        ct.getContentType().visit(this);
    }

    @Override
    public void modelGroupDecl(XSModelGroupDecl decl) {
        if (!this.visited.add(decl)) {
            return;
        }
        this.modelGroup(decl.getModelGroup());
    }

    @Override
    public void modelGroup(XSModelGroup group2) {
        if (!this.visited.add(group2)) {
            return;
        }
        for (XSParticle p : group2.getChildren()) {
            this.particle(p);
        }
    }

    @Override
    public void particle(XSParticle particle2) {
        particle2.getTerm().visit(this);
    }

    @Override
    public void simpleType(XSSimpleType simpleType2) {
    }

    @Override
    public void annotation(XSAnnotation ann) {
    }

    @Override
    public void attGroupDecl(XSAttGroupDecl decl) {
    }

    @Override
    public void attributeDecl(XSAttributeDecl decl) {
    }

    @Override
    public void attributeUse(XSAttributeUse use) {
    }

    @Override
    public void facet(XSFacet facet2) {
    }

    @Override
    public void notation(XSNotation notation2) {
    }

    @Override
    public void identityConstraint(XSIdentityConstraint decl) {
    }

    @Override
    public void xpath(XSXPath xp) {
    }

    @Override
    public void wildcard(XSWildcard wc) {
    }

    @Override
    public void empty(XSContentType empty) {
    }

    private void refer(XSComponent source2, XSType target) {
        Set<XSComponent> r = this.referers.get(target);
        if (r == null) {
            r = new HashSet<XSComponent>();
            this.referers.put(target, r);
        }
        r.add(source2);
    }
}

