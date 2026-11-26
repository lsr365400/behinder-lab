/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.dtd.bindinfo;

import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIAttribute;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIConstructor;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIContent;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIConversion;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIEnumeration;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIUserConversion;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.BindInfo;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.DOMLocator;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.DOMUtil;
import com.sun.xml.internal.bind.api.impl.NameConverter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.namespace.QName;
import org.w3c.dom.Element;
import org.xml.sax.Locator;

public final class BIElement {
    final BindInfo parent;
    private final Element e;
    public final CClassInfo clazz;
    private final List<BIContent> contents = new ArrayList<BIContent>();
    private final Map<String, BIConversion> conversions = new HashMap<String, BIConversion>();
    private BIContent rest;
    private final Map<String, BIAttribute> attributes = new HashMap<String, BIAttribute>();
    private final List<BIConstructor> constructors = new ArrayList<BIConstructor>();
    private final String className;

    BIElement(BindInfo bi, Element _e) {
        BIConversion c;
        this.parent = bi;
        this.e = _e;
        Element c2 = DOMUtil.getElement(this.e, "content");
        if (c2 != null) {
            if (DOMUtil.getAttribute(c2, "property") != null) {
                this.rest = BIContent.create(c2, this);
            } else {
                for (Element p : DOMUtil.getChildElements(c2)) {
                    if (p.getLocalName().equals("rest")) {
                        this.rest = BIContent.create(p, this);
                        continue;
                    }
                    this.contents.add(BIContent.create(p, this));
                }
            }
        }
        for (Element atr : DOMUtil.getChildElements(this.e, "attribute")) {
            BIAttribute a = new BIAttribute(this, atr);
            this.attributes.put(a.name(), a);
        }
        if (this.isClass()) {
            Object className = DOMUtil.getAttribute(this.e, "class");
            if (className == null) {
                className = NameConverter.standard.toClassName(this.name());
            }
            this.className = className;
        } else {
            this.className = null;
        }
        for (Element conv : DOMUtil.getChildElements(this.e, "conversion")) {
            c = new BIUserConversion(bi, conv);
            this.conversions.put(c.name(), c);
        }
        for (Element en : DOMUtil.getChildElements(this.e, "enumeration")) {
            c = BIEnumeration.create(en, this);
            this.conversions.put(c.name(), c);
        }
        for (Element c3 : DOMUtil.getChildElements(this.e, "constructor")) {
            this.constructors.add(new BIConstructor(c3));
        }
        String name = this.name();
        QName tagName = new QName("", name);
        this.clazz = new CClassInfo(this.parent.model, this.parent.getTargetPackage(), this.className, this.getLocation(), null, tagName, null, null);
    }

    public Locator getLocation() {
        return DOMLocator.getLocationInfo(this.e);
    }

    public String name() {
        return DOMUtil.getAttribute(this.e, "name");
    }

    public boolean isClass() {
        return "class".equals(this.e.getAttribute("type"));
    }

    public boolean isRoot() {
        return "true".equals(this.e.getAttribute("root"));
    }

    public String getClassName() {
        return this.className;
    }

    public void declareConstructors(CClassInfo src) {
        for (BIConstructor c : this.constructors) {
            c.createDeclaration(src);
        }
    }

    public BIConversion getConversion() {
        String cnv = DOMUtil.getAttribute(this.e, "convert");
        if (cnv == null) {
            return null;
        }
        return this.conversion(cnv);
    }

    public BIConversion conversion(String name) {
        BIConversion r = this.conversions.get(name);
        if (r != null) {
            return r;
        }
        return this.parent.conversion(name);
    }

    public List<BIContent> getContents() {
        return this.contents;
    }

    public BIAttribute attribute(String name) {
        return this.attributes.get(name);
    }

    public BIContent getRest() {
        return this.rest;
    }

    public Locator getSourceLocation() {
        return DOMLocator.getLocationInfo(this.e);
    }
}

