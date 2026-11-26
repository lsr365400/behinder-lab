/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.util;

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
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.XSXPath;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import java.util.Locale;
import java.util.ResourceBundle;

public class NameGetter
implements XSFunction<String> {
    private final Locale locale;
    public static final XSFunction theInstance = new NameGetter(null);

    public NameGetter(Locale _locale) {
        this.locale = _locale;
    }

    public static String get(XSComponent comp) {
        return (String)comp.apply(theInstance);
    }

    @Override
    public String annotation(XSAnnotation ann) {
        return this.localize("annotation");
    }

    @Override
    public String attGroupDecl(XSAttGroupDecl decl) {
        return this.localize("attGroupDecl");
    }

    @Override
    public String attributeUse(XSAttributeUse use) {
        return this.localize("attributeUse");
    }

    @Override
    public String attributeDecl(XSAttributeDecl decl) {
        return this.localize("attributeDecl");
    }

    @Override
    public String complexType(XSComplexType type) {
        return this.localize("complexType");
    }

    @Override
    public String schema(XSSchema schema) {
        return this.localize("schema");
    }

    @Override
    public String facet(XSFacet facet2) {
        return this.localize("facet");
    }

    @Override
    public String simpleType(XSSimpleType simpleType2) {
        return this.localize("simpleType");
    }

    @Override
    public String particle(XSParticle particle2) {
        return this.localize("particle");
    }

    @Override
    public String empty(XSContentType empty) {
        return this.localize("empty");
    }

    @Override
    public String wildcard(XSWildcard wc) {
        return this.localize("wildcard");
    }

    @Override
    public String modelGroupDecl(XSModelGroupDecl decl) {
        return this.localize("modelGroupDecl");
    }

    @Override
    public String modelGroup(XSModelGroup group2) {
        return this.localize("modelGroup");
    }

    @Override
    public String elementDecl(XSElementDecl decl) {
        return this.localize("elementDecl");
    }

    @Override
    public String notation(XSNotation n) {
        return this.localize("notation");
    }

    @Override
    public String identityConstraint(XSIdentityConstraint decl) {
        return this.localize("idConstraint");
    }

    @Override
    public String xpath(XSXPath xpath2) {
        return this.localize("xpath");
    }

    private String localize(String key) {
        ResourceBundle rb = this.locale == null ? ResourceBundle.getBundle(NameGetter.class.getName()) : ResourceBundle.getBundle(NameGetter.class.getName(), this.locale);
        return rb.getString(key);
    }
}

