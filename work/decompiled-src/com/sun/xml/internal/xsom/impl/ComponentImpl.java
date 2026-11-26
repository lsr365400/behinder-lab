/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.SCD;
import com.sun.xml.internal.xsom.XSAnnotation;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSSchemaSet;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.SchemaImpl;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.parser.SchemaDocument;
import com.sun.xml.internal.xsom.util.ComponentNameFunction;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import javax.xml.namespace.NamespaceContext;
import org.xml.sax.Locator;

public abstract class ComponentImpl
implements XSComponent {
    protected final SchemaDocumentImpl ownerDocument;
    private AnnotationImpl annotation;
    private final Locator locator;
    private Object foreignAttributes;

    protected ComponentImpl(SchemaDocumentImpl _owner, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl fa) {
        this.ownerDocument = _owner;
        this.annotation = _annon;
        this.locator = _loc;
        this.foreignAttributes = fa;
    }

    @Override
    public SchemaImpl getOwnerSchema() {
        if (this.ownerDocument == null) {
            return null;
        }
        return this.ownerDocument.getSchema();
    }

    @Override
    public XSSchemaSet getRoot() {
        if (this.ownerDocument == null) {
            return null;
        }
        return this.getOwnerSchema().getRoot();
    }

    @Override
    public SchemaDocument getSourceDocument() {
        return this.ownerDocument;
    }

    @Override
    public final XSAnnotation getAnnotation() {
        return this.annotation;
    }

    @Override
    public XSAnnotation getAnnotation(boolean createIfNotExist) {
        if (createIfNotExist && this.annotation == null) {
            this.annotation = new AnnotationImpl();
        }
        return this.annotation;
    }

    @Override
    public final Locator getLocator() {
        return this.locator;
    }

    public List<ForeignAttributesImpl> getForeignAttributes() {
        List<ForeignAttributesImpl> t2 = this.foreignAttributes;
        if (t2 == null) {
            return Collections.EMPTY_LIST;
        }
        if (t2 instanceof List) {
            return t2;
        }
        t2 = this.foreignAttributes = this.convertToList((ForeignAttributesImpl)((Object)t2));
        return t2;
    }

    @Override
    public String getForeignAttribute(String nsUri, String localName) {
        for (ForeignAttributesImpl fa : this.getForeignAttributes()) {
            String v = fa.getValue(nsUri, localName);
            if (v == null) continue;
            return v;
        }
        return null;
    }

    private List<ForeignAttributesImpl> convertToList(ForeignAttributesImpl fa) {
        ArrayList<ForeignAttributesImpl> lst = new ArrayList<ForeignAttributesImpl>();
        while (fa != null) {
            lst.add(fa);
            fa = fa.next;
        }
        return Collections.unmodifiableList(lst);
    }

    @Override
    public Collection<XSComponent> select(String scd, NamespaceContext nsContext) {
        try {
            return SCD.create(scd, nsContext).select(this);
        } catch (ParseException e) {
            throw new IllegalArgumentException(e);
        }
    }

    @Override
    public XSComponent selectSingle(String scd, NamespaceContext nsContext) {
        try {
            return SCD.create(scd, nsContext).selectSingle(this);
        } catch (ParseException e) {
            throw new IllegalArgumentException(e);
        }
    }

    public String toString() {
        return this.apply(new ComponentNameFunction());
    }
}

