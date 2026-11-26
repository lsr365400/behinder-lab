/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSNotation;
import com.sun.xml.internal.xsom.XSSchema;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSType;
import java.util.Collection;
import java.util.Iterator;
import javax.xml.namespace.NamespaceContext;

public interface XSSchemaSet {
    public XSSchema getSchema(String var1);

    public XSSchema getSchema(int var1);

    public int getSchemaSize();

    public Iterator<XSSchema> iterateSchema();

    public Collection<XSSchema> getSchemas();

    public XSType getType(String var1, String var2);

    public XSSimpleType getSimpleType(String var1, String var2);

    public XSAttributeDecl getAttributeDecl(String var1, String var2);

    public XSElementDecl getElementDecl(String var1, String var2);

    public XSModelGroupDecl getModelGroupDecl(String var1, String var2);

    public XSAttGroupDecl getAttGroupDecl(String var1, String var2);

    public XSComplexType getComplexType(String var1, String var2);

    public XSIdentityConstraint getIdentityConstraint(String var1, String var2);

    public Iterator<XSElementDecl> iterateElementDecls();

    public Iterator<XSType> iterateTypes();

    public Iterator<XSAttributeDecl> iterateAttributeDecls();

    public Iterator<XSAttGroupDecl> iterateAttGroupDecls();

    public Iterator<XSModelGroupDecl> iterateModelGroupDecls();

    public Iterator<XSSimpleType> iterateSimpleTypes();

    public Iterator<XSComplexType> iterateComplexTypes();

    public Iterator<XSNotation> iterateNotations();

    public Iterator<XSIdentityConstraint> iterateIdentityConstraints();

    public XSComplexType getAnyType();

    public XSSimpleType getAnySimpleType();

    public XSContentType getEmpty();

    public Collection<XSComponent> select(String var1, NamespaceContext var2);

    public XSComponent selectSingle(String var1, NamespaceContext var2);
}

