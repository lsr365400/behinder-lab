/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.ForeignAttributes;
import com.sun.xml.internal.xsom.XSAnnotation;
import com.sun.xml.internal.xsom.XSSchema;
import com.sun.xml.internal.xsom.XSSchemaSet;
import com.sun.xml.internal.xsom.parser.SchemaDocument;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import java.util.Collection;
import java.util.List;
import javax.xml.namespace.NamespaceContext;
import org.xml.sax.Locator;

public interface XSComponent {
    public XSAnnotation getAnnotation();

    public XSAnnotation getAnnotation(boolean var1);

    public List<? extends ForeignAttributes> getForeignAttributes();

    public String getForeignAttribute(String var1, String var2);

    public Locator getLocator();

    public XSSchema getOwnerSchema();

    public XSSchemaSet getRoot();

    public SchemaDocument getSourceDocument();

    public Collection<XSComponent> select(String var1, NamespaceContext var2);

    public XSComponent selectSingle(String var1, NamespaceContext var2);

    public void visit(XSVisitor var1);

    public <T> T apply(XSFunction<T> var1);
}

