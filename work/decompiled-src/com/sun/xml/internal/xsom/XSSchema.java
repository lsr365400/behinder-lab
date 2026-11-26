/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSNotation;
import com.sun.xml.internal.xsom.XSSchemaSet;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.parser.SchemaDocument;
import java.util.Iterator;
import java.util.Map;

public interface XSSchema
extends XSComponent {
    public String getTargetNamespace();

    public Map<String, XSAttributeDecl> getAttributeDecls();

    public Iterator<XSAttributeDecl> iterateAttributeDecls();

    public XSAttributeDecl getAttributeDecl(String var1);

    public Map<String, XSElementDecl> getElementDecls();

    public Iterator<XSElementDecl> iterateElementDecls();

    public XSElementDecl getElementDecl(String var1);

    public Map<String, XSAttGroupDecl> getAttGroupDecls();

    public Iterator<XSAttGroupDecl> iterateAttGroupDecls();

    public XSAttGroupDecl getAttGroupDecl(String var1);

    public Map<String, XSModelGroupDecl> getModelGroupDecls();

    public Iterator<XSModelGroupDecl> iterateModelGroupDecls();

    public XSModelGroupDecl getModelGroupDecl(String var1);

    public Map<String, XSType> getTypes();

    public Iterator<XSType> iterateTypes();

    public XSType getType(String var1);

    public Map<String, XSSimpleType> getSimpleTypes();

    public Iterator<XSSimpleType> iterateSimpleTypes();

    public XSSimpleType getSimpleType(String var1);

    public Map<String, XSComplexType> getComplexTypes();

    public Iterator<XSComplexType> iterateComplexTypes();

    public XSComplexType getComplexType(String var1);

    public Map<String, XSNotation> getNotations();

    public Iterator<XSNotation> iterateNotations();

    public XSNotation getNotation(String var1);

    public Map<String, XSIdentityConstraint> getIdentityConstraints();

    public XSIdentityConstraint getIdentityConstraint(String var1);

    @Override
    public SchemaDocument getSourceDocument();

    @Override
    public XSSchemaSet getRoot();
}

