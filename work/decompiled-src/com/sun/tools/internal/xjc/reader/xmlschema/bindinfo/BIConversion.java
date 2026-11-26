/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.bindinfo;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JClassAlreadyExistsException;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JConditional;
import com.sun.codemodel.internal.JDefinedClass;
import com.sun.codemodel.internal.JExpr;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JMethod;
import com.sun.codemodel.internal.JPackage;
import com.sun.codemodel.internal.JType;
import com.sun.codemodel.internal.JVar;
import com.sun.tools.internal.xjc.ErrorReceiver;
import com.sun.tools.internal.xjc.model.CAdapter;
import com.sun.tools.internal.xjc.model.CBuiltinLeafInfo;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.model.TypeUseFactory;
import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.tools.internal.xjc.reader.TypeUtil;
import com.sun.tools.internal.xjc.reader.xmlschema.ClassSelector;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.AbstractDeclarationImpl;
import com.sun.xml.internal.xsom.XSSimpleType;
import javax.xml.bind.DatatypeConverter;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.adapters.XmlAdapter;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public abstract class BIConversion
extends AbstractDeclarationImpl {
    public static final QName NAME = new QName("http://java.sun.com/xml/ns/jaxb", "conversion");

    @Deprecated
    public BIConversion(Locator loc) {
        super(loc);
    }

    protected BIConversion() {
    }

    public abstract TypeUse getTypeUse(XSSimpleType var1);

    @Override
    public QName getName() {
        return NAME;
    }

    public static final class Static
    extends BIConversion {
        private final TypeUse transducer;

        public Static(Locator loc, TypeUse transducer) {
            super(loc);
            this.transducer = transducer;
        }

        @Override
        public TypeUse getTypeUse(XSSimpleType owner) {
            return this.transducer;
        }
    }

    @XmlRootElement(name="javaType")
    public static class User
    extends BIConversion {
        @XmlAttribute
        private String parseMethod;
        @XmlAttribute
        private String printMethod;
        @XmlAttribute(name="name")
        private String type = "java.lang.String";
        private JType inMemoryType;
        private TypeUse typeUse;
        private static final String[] knownBases = new String[]{"Float", "Double", "Byte", "Short", "Int", "Long", "Boolean"};
        public static final QName NAME = new QName("http://java.sun.com/xml/ns/jaxb", "javaType");

        public User(Locator loc, String parseMethod, String printMethod, JType inMemoryType) {
            super(loc);
            this.parseMethod = parseMethod;
            this.printMethod = printMethod;
            this.inMemoryType = inMemoryType;
        }

        public User() {
        }

        @Override
        public TypeUse getTypeUse(XSSimpleType owner) {
            if (this.typeUse != null) {
                return this.typeUse;
            }
            JCodeModel cm = this.getCodeModel();
            if (this.inMemoryType == null) {
                this.inMemoryType = TypeUtil.getType(cm, this.type, Ring.get(ErrorReceiver.class), this.getLocation());
            }
            JDefinedClass adapter = this.generateAdapter(this.parseMethodFor(owner), this.printMethodFor(owner), owner);
            this.typeUse = TypeUseFactory.adapt(CBuiltinLeafInfo.STRING, new CAdapter(adapter));
            return this.typeUse;
        }

        private JDefinedClass generateAdapter(String parseMethod, String printMethod, XSSimpleType owner) {
            int idx;
            int idx2;
            JDefinedClass adapter = null;
            int id = 1;
            while (adapter == null) {
                try {
                    JPackage pkg = Ring.get(ClassSelector.class).getClassScope().getOwnerPackage();
                    adapter = pkg._class("Adapter" + id);
                } catch (JClassAlreadyExistsException e) {
                    ++id;
                }
            }
            JClass bim = this.inMemoryType.boxify();
            adapter._extends(this.getCodeModel().ref(XmlAdapter.class).narrow((Class<?>)String.class).narrow(bim));
            JMethod unmarshal = adapter.method(1, bim, "unmarshal");
            JVar $value = unmarshal.param(String.class, "value");
            JExpression inv = parseMethod.equals("new") ? JExpr._new(bim).arg($value) : ((idx2 = parseMethod.lastIndexOf(46)) < 0 ? bim.staticInvoke(parseMethod).arg($value) : JExpr.direct(parseMethod + "(value)"));
            unmarshal.body()._return(inv);
            JMethod marshal = adapter.method(1, String.class, "marshal");
            $value = marshal.param(bim, "value");
            if (printMethod.startsWith("javax.xml.bind.DatatypeConverter.")) {
                marshal.body()._if($value.eq(JExpr._null()))._then()._return(JExpr._null());
            }
            if ((idx = printMethod.lastIndexOf(46)) < 0) {
                inv = $value.invoke(printMethod);
                JConditional jcon = marshal.body()._if($value.eq(JExpr._null()));
                jcon._then()._return(JExpr._null());
            } else if (this.printMethod == null) {
                JType t2 = this.inMemoryType.unboxify();
                inv = JExpr.direct(printMethod + "((" + this.findBaseConversion(owner).toLowerCase() + ")(" + t2.fullName() + ")value)");
            } else {
                inv = JExpr.direct(printMethod + "(value)");
            }
            marshal.body()._return(inv);
            return adapter;
        }

        private String printMethodFor(XSSimpleType owner) {
            String method;
            if (this.printMethod != null) {
                return this.printMethod;
            }
            if (this.inMemoryType.unboxify().isPrimitive() && (method = this.getConversionMethod("print", owner)) != null) {
                return method;
            }
            return "toString";
        }

        private String parseMethodFor(XSSimpleType owner) {
            String method;
            if (this.parseMethod != null) {
                return this.parseMethod;
            }
            if (this.inMemoryType.unboxify().isPrimitive() && (method = this.getConversionMethod("parse", owner)) != null) {
                return '(' + this.inMemoryType.unboxify().fullName() + ')' + method;
            }
            return "new";
        }

        private String getConversionMethod(String methodPrefix, XSSimpleType owner) {
            String bc = this.findBaseConversion(owner);
            if (bc == null) {
                return null;
            }
            return DatatypeConverter.class.getName() + '.' + methodPrefix + bc;
        }

        private String findBaseConversion(XSSimpleType owner) {
            for (XSSimpleType st = owner; st != null; st = st.getSimpleBaseType()) {
                if (!"http://www.w3.org/2001/XMLSchema".equals(st.getTargetNamespace())) continue;
                String name = st.getName().intern();
                for (String s : knownBases) {
                    if (!name.equalsIgnoreCase(s)) continue;
                    return s;
                }
            }
            return null;
        }

        @Override
        public QName getName() {
            return NAME;
        }
    }

    @XmlRootElement(name="javaType", namespace="http://java.sun.com/xml/ns/jaxb/xjc")
    public static class UserAdapter
    extends BIConversion {
        @XmlAttribute(name="name")
        private String type = null;
        @XmlAttribute
        private String adapter = null;
        private TypeUse typeUse;

        @Override
        public TypeUse getTypeUse(XSSimpleType owner) {
            JDefinedClass a;
            if (this.typeUse != null) {
                return this.typeUse;
            }
            JCodeModel cm = this.getCodeModel();
            try {
                a = cm._class(this.adapter);
                a.hide();
                a._extends(cm.ref(XmlAdapter.class).narrow((Class<?>)String.class).narrow(cm.ref(this.type)));
            } catch (JClassAlreadyExistsException e) {
                a = e.getExistingClass();
            }
            this.typeUse = TypeUseFactory.adapt(CBuiltinLeafInfo.STRING, new CAdapter(a));
            return this.typeUse;
        }
    }
}

