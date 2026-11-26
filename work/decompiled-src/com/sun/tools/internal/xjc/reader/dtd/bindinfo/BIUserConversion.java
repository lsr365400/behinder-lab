/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.dtd.bindinfo;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JClassAlreadyExistsException;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JDefinedClass;
import com.sun.codemodel.internal.JExpr;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JMethod;
import com.sun.codemodel.internal.JPackage;
import com.sun.codemodel.internal.JPrimitiveType;
import com.sun.codemodel.internal.JType;
import com.sun.codemodel.internal.JVar;
import com.sun.tools.internal.xjc.model.CAdapter;
import com.sun.tools.internal.xjc.model.CBuiltinLeafInfo;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.model.TypeUseFactory;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.BIConversion;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.BindInfo;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.DOMLocator;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.DOMUtil;
import com.sun.xml.internal.bind.v2.util.XmlFactory;
import java.io.IOException;
import java.io.StringReader;
import java.util.Map;
import javax.xml.bind.annotation.adapters.XmlAdapter;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

public class BIUserConversion
implements BIConversion {
    private final BindInfo owner;
    private final Element e;

    BIUserConversion(BindInfo bi, Element _e) {
        this.owner = bi;
        this.e = _e;
    }

    private static void add(Map<String, BIConversion> m, BIConversion c) {
        m.put(c.name(), c);
    }

    static void addBuiltinConversions(BindInfo bi, Map<String, BIConversion> m) {
        BIUserConversion.add(m, new BIUserConversion(bi, BIUserConversion.parse("<conversion name='boolean' type='java.lang.Boolean' parse='getBoolean' />")));
        BIUserConversion.add(m, new BIUserConversion(bi, BIUserConversion.parse("<conversion name='byte' type='java.lang.Byte' parse='parseByte' />")));
        BIUserConversion.add(m, new BIUserConversion(bi, BIUserConversion.parse("<conversion name='short' type='java.lang.Short' parse='parseShort' />")));
        BIUserConversion.add(m, new BIUserConversion(bi, BIUserConversion.parse("<conversion name='int' type='java.lang.Integer' parse='parseInt' />")));
        BIUserConversion.add(m, new BIUserConversion(bi, BIUserConversion.parse("<conversion name='long' type='java.lang.Long' parse='parseLong' />")));
        BIUserConversion.add(m, new BIUserConversion(bi, BIUserConversion.parse("<conversion name='float' type='java.lang.Float' parse='parseFloat' />")));
        BIUserConversion.add(m, new BIUserConversion(bi, BIUserConversion.parse("<conversion name='double' type='java.lang.Double' parse='parseDouble' />")));
    }

    private static Element parse(String text) {
        try {
            DocumentBuilderFactory dbf = XmlFactory.createDocumentBuilderFactory(false);
            InputSource is = new InputSource(new StringReader(text));
            return dbf.newDocumentBuilder().parse(is).getDocumentElement();
        } catch (SAXException x) {
            throw new Error(x);
        } catch (IOException x) {
            throw new Error(x);
        } catch (ParserConfigurationException x) {
            throw new Error(x);
        }
    }

    public Locator getSourceLocation() {
        return DOMLocator.getLocationInfo(this.e);
    }

    @Override
    public String name() {
        return DOMUtil.getAttribute(this.e, "name");
    }

    @Override
    public TypeUse getTransducer() {
        String print;
        String parse;
        String type;
        String ws = DOMUtil.getAttribute(this.e, "whitespace");
        if (ws == null) {
            ws = "collapse";
        }
        if ((type = DOMUtil.getAttribute(this.e, "type")) == null) {
            type = this.name();
        }
        JType t2 = null;
        int idx = type.lastIndexOf(46);
        if (idx < 0) {
            try {
                t2 = JPrimitiveType.parse(this.owner.codeModel, type);
            } catch (IllegalArgumentException ex) {
                type = this.owner.getTargetPackage().name() + '.' + type;
            }
        }
        if (t2 == null) {
            try {
                JDefinedClass cls = this.owner.codeModel._class(type);
                cls.hide();
                t2 = cls;
            } catch (JClassAlreadyExistsException ex) {
                t2 = ex.getExistingClass();
            }
        }
        if ((parse = DOMUtil.getAttribute(this.e, "parse")) == null) {
            parse = "new";
        }
        if ((print = DOMUtil.getAttribute(this.e, "print")) == null) {
            print = "toString";
        }
        JDefinedClass adapter = this.generateAdapter(this.owner.codeModel, parse, print, t2.boxify());
        return TypeUseFactory.adapt(CBuiltinLeafInfo.STRING, new CAdapter(adapter));
    }

    private JDefinedClass generateAdapter(JCodeModel cm, String parseMethod, String printMethod, JClass inMemoryType) {
        int idx;
        JDefinedClass adapter = null;
        int id = 1;
        while (adapter == null) {
            try {
                JPackage pkg = this.owner.getTargetPackage();
                adapter = pkg._class("Adapter" + id);
            } catch (JClassAlreadyExistsException ex) {
                ++id;
            }
        }
        adapter._extends(cm.ref(XmlAdapter.class).narrow((Class<?>)String.class).narrow(inMemoryType));
        JMethod unmarshal = adapter.method(1, inMemoryType, "unmarshal");
        JVar $value = unmarshal.param(String.class, "value");
        JExpression inv = parseMethod.equals("new") ? JExpr._new(inMemoryType).arg($value) : ((idx = parseMethod.lastIndexOf(46)) < 0 ? inMemoryType.staticInvoke(parseMethod).arg($value) : JExpr.direct(parseMethod + "(value)"));
        unmarshal.body()._return(inv);
        JMethod marshal = adapter.method(1, String.class, "marshal");
        $value = marshal.param(inMemoryType, "value");
        int idx2 = printMethod.lastIndexOf(46);
        inv = idx2 < 0 ? $value.invoke(printMethod) : JExpr.direct(printMethod + "(value)");
        marshal.body()._return(inv);
        return adapter;
    }
}

