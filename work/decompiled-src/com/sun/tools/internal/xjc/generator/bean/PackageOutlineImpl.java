/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.bean;

import com.sun.codemodel.internal.JDefinedClass;
import com.sun.codemodel.internal.JPackage;
import com.sun.tools.internal.xjc.generator.annotation.spec.XmlSchemaWriter;
import com.sun.tools.internal.xjc.generator.bean.BeanGenerator;
import com.sun.tools.internal.xjc.generator.bean.ClassOutlineImpl;
import com.sun.tools.internal.xjc.generator.bean.DualObjectFactoryGenerator;
import com.sun.tools.internal.xjc.generator.bean.ObjectFactoryGenerator;
import com.sun.tools.internal.xjc.generator.bean.PublicObjectFactoryGenerator;
import com.sun.tools.internal.xjc.model.CAttributePropertyInfo;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CElement;
import com.sun.tools.internal.xjc.model.CElementPropertyInfo;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.model.CPropertyVisitor;
import com.sun.tools.internal.xjc.model.CReferencePropertyInfo;
import com.sun.tools.internal.xjc.model.CTypeRef;
import com.sun.tools.internal.xjc.model.CValuePropertyInfo;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.outline.Aspect;
import com.sun.tools.internal.xjc.outline.PackageOutline;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.xml.bind.annotation.XmlNsForm;
import javax.xml.namespace.QName;

public final class PackageOutlineImpl
implements PackageOutline {
    private final Model _model;
    private final JPackage _package;
    private final ObjectFactoryGenerator objectFactoryGenerator;
    final Set<ClassOutlineImpl> classes = new HashSet<ClassOutlineImpl>();
    private final Set<ClassOutlineImpl> classesView = Collections.unmodifiableSet(this.classes);
    private String mostUsedNamespaceURI;
    private XmlNsForm elementFormDefault;
    private XmlNsForm attributeFormDefault;
    private HashMap<String, Integer> uriCountMap = new HashMap();
    private HashMap<String, Integer> propUriCountMap = new HashMap();

    @Override
    public String getMostUsedNamespaceURI() {
        return this.mostUsedNamespaceURI;
    }

    @Override
    public XmlNsForm getAttributeFormDefault() {
        assert (this.attributeFormDefault != null);
        return this.attributeFormDefault;
    }

    @Override
    public XmlNsForm getElementFormDefault() {
        assert (this.elementFormDefault != null);
        return this.elementFormDefault;
    }

    @Override
    public JPackage _package() {
        return this._package;
    }

    @Override
    public ObjectFactoryGenerator objectFactoryGenerator() {
        return this.objectFactoryGenerator;
    }

    public Set<ClassOutlineImpl> getClasses() {
        return this.classesView;
    }

    @Override
    public JDefinedClass objectFactory() {
        return this.objectFactoryGenerator.getObjectFactory();
    }

    protected PackageOutlineImpl(BeanGenerator outline, Model model, JPackage _pkg) {
        this._model = model;
        this._package = _pkg;
        switch (model.strategy) {
            case BEAN_ONLY: {
                this.objectFactoryGenerator = new PublicObjectFactoryGenerator(outline, model, _pkg);
                break;
            }
            case INTF_AND_IMPL: {
                this.objectFactoryGenerator = new DualObjectFactoryGenerator(outline, model, _pkg);
                break;
            }
            default: {
                throw new IllegalStateException();
            }
        }
    }

    public void calcDefaultValues() {
        if (!this._model.isPackageLevelAnnotations()) {
            this.mostUsedNamespaceURI = "";
            this.elementFormDefault = XmlNsForm.UNQUALIFIED;
            return;
        }
        CPropertyVisitor<Void> propVisitor = new CPropertyVisitor<Void>(){

            @Override
            public Void onElement(CElementPropertyInfo p) {
                for (CTypeRef tr : p.getTypes()) {
                    PackageOutlineImpl.this.countURI(PackageOutlineImpl.this.propUriCountMap, tr.getTagName());
                }
                return null;
            }

            @Override
            public Void onReference(CReferencePropertyInfo p) {
                for (CElement e : p.getElements()) {
                    PackageOutlineImpl.this.countURI(PackageOutlineImpl.this.propUriCountMap, e.getElementName());
                }
                return null;
            }

            @Override
            public Void onAttribute(CAttributePropertyInfo p) {
                return null;
            }

            @Override
            public Void onValue(CValuePropertyInfo p) {
                return null;
            }
        };
        for (ClassOutlineImpl co : this.classes) {
            CClassInfo ci = co.target;
            this.countURI(this.uriCountMap, ci.getTypeName());
            this.countURI(this.uriCountMap, ci.getElementName());
            for (CPropertyInfo p : ci.getProperties()) {
                p.accept(propVisitor);
            }
        }
        this.mostUsedNamespaceURI = this.getMostUsedURI(this.uriCountMap);
        this.elementFormDefault = this.getFormDefault();
        this.attributeFormDefault = XmlNsForm.UNQUALIFIED;
        try {
            XmlNsForm modelValue;
            this.attributeFormDefault = modelValue = this._model.getAttributeFormDefault(this.mostUsedNamespaceURI);
        } catch (Exception modelValue) {
            // empty catch block
        }
        if (!this.mostUsedNamespaceURI.equals("") || this.elementFormDefault == XmlNsForm.QUALIFIED || this.attributeFormDefault == XmlNsForm.QUALIFIED) {
            XmlSchemaWriter w = this._model.strategy.getPackage(this._package, Aspect.IMPLEMENTATION).annotate2(XmlSchemaWriter.class);
            if (!this.mostUsedNamespaceURI.equals("")) {
                w.namespace(this.mostUsedNamespaceURI);
            }
            if (this.elementFormDefault == XmlNsForm.QUALIFIED) {
                w.elementFormDefault(this.elementFormDefault);
            }
            if (this.attributeFormDefault == XmlNsForm.QUALIFIED) {
                w.attributeFormDefault(this.attributeFormDefault);
            }
        }
    }

    private void countURI(HashMap<String, Integer> map, QName qname2) {
        if (qname2 == null) {
            return;
        }
        String uri = qname2.getNamespaceURI();
        if (map.containsKey(uri)) {
            map.put(uri, map.get(uri) + 1);
        } else {
            map.put(uri, 1);
        }
    }

    private String getMostUsedURI(HashMap<String, Integer> map) {
        String mostPopular = null;
        int count = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            String uri = e.getKey();
            int uriCount = e.getValue();
            if (mostPopular == null) {
                mostPopular = uri;
                count = uriCount;
                continue;
            }
            if (uriCount <= count && (uriCount != count || !mostPopular.equals(""))) continue;
            mostPopular = uri;
            count = uriCount;
        }
        if (mostPopular == null) {
            return "";
        }
        return mostPopular;
    }

    private XmlNsForm getFormDefault() {
        if (this.getMostUsedURI(this.propUriCountMap).equals("")) {
            return XmlNsForm.UNQUALIFIED;
        }
        return XmlNsForm.QUALIFIED;
    }
}

