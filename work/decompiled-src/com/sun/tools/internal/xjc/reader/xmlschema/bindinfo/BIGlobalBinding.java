/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.bindinfo;

import com.sun.codemodel.internal.ClassType;
import com.sun.codemodel.internal.JClassAlreadyExistsException;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JDefinedClass;
import com.sun.tools.internal.xjc.ErrorReceiver;
import com.sun.tools.internal.xjc.generator.bean.ImplStructureStrategy;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.tools.internal.xjc.reader.xmlschema.SimpleTypeBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.AbstractDeclarationImpl;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIConversion;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIProperty;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BISerializable;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BindInfo;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.CollectionTypeAttribute;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.EnumMemberMode;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.LocalScoping;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.Messages;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.OptionalPropertyMode;
import com.sun.tools.internal.xjc.util.ReadOnlyAdapter;
import com.sun.xml.internal.bind.api.impl.NameConverter;
import com.sun.xml.internal.xsom.XSDeclaration;
import com.sun.xml.internal.xsom.XSSchemaSet;
import com.sun.xml.internal.xsom.XSSimpleType;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.namespace.QName;

@XmlRootElement(name="globalBindings")
public final class BIGlobalBinding
extends AbstractDeclarationImpl {
    @XmlTransient
    public NameConverter nameConverter = NameConverter.standard;
    @XmlAttribute(name="enableJavaNamingConventions")
    boolean isJavaNamingConventionEnabled = true;
    @XmlAttribute(name="mapSimpleTypeDef")
    boolean simpleTypeSubstitution = false;
    @XmlTransient
    private BIProperty defaultProperty;
    @XmlAttribute
    private boolean fixedAttributeAsConstantProperty = false;
    @XmlAttribute
    private CollectionTypeAttribute collectionType = new CollectionTypeAttribute();
    @XmlAttribute(name="typesafeEnumMemberName")
    EnumMemberMode generateEnumMemberName = EnumMemberMode.SKIP;
    @XmlAttribute(name="generateValueClass")
    ImplStructureStrategy codeGenerationStrategy = ImplStructureStrategy.BEAN_ONLY;
    @XmlAttribute(name="typesafeEnumBase")
    private Set<QName> enumBaseTypes;
    @XmlElement
    private BISerializable serializable = null;
    @XmlElement(namespace="http://java.sun.com/xml/ns/jaxb/xjc")
    ClassNameBean superClass = null;
    @XmlElement(namespace="http://java.sun.com/xml/ns/jaxb/xjc")
    ClassNameBean superInterface = null;
    @XmlElement(name="simple", namespace="http://java.sun.com/xml/ns/jaxb/xjc")
    String simpleMode = null;
    @XmlElement(name="treatRestrictionLikeNewType", namespace="http://java.sun.com/xml/ns/jaxb/xjc")
    String treatRestrictionLikeNewType = null;
    @XmlAttribute
    boolean generateElementClass = false;
    @XmlAttribute
    boolean generateMixedExtensions = false;
    @XmlElement(namespace="http://java.sun.com/xml/ns/jaxb/xjc")
    Boolean generateElementProperty = null;
    @XmlAttribute
    boolean choiceContentProperty = false;
    @XmlAttribute
    OptionalPropertyMode optionalProperty = OptionalPropertyMode.WRAPPER;
    @XmlAttribute(name="typesafeEnumMaxMembers")
    int defaultEnumMemberSizeCap = 256;
    @XmlAttribute(name="localScoping")
    LocalScoping flattenClasses = LocalScoping.NESTED;
    @XmlTransient
    private final Map<QName, BIConversion> globalConversions = new HashMap<QName, BIConversion>();
    @XmlElement(namespace="http://java.sun.com/xml/ns/jaxb/xjc")
    String noMarshaller = null;
    @XmlElement(namespace="http://java.sun.com/xml/ns/jaxb/xjc")
    String noUnmarshaller = null;
    @XmlElement(namespace="http://java.sun.com/xml/ns/jaxb/xjc")
    String noValidator = null;
    @XmlElement(namespace="http://java.sun.com/xml/ns/jaxb/xjc")
    String noValidatingUnmarshaller = null;
    @XmlElement(namespace="http://java.sun.com/xml/ns/jaxb/xjc")
    TypeSubstitutionElement typeSubstitution = null;
    public static final QName NAME = new QName("http://java.sun.com/xml/ns/jaxb", "globalBindings");

    @XmlAttribute
    void setUnderscoreBinding(UnderscoreBinding ub) {
        this.nameConverter = ub.nc;
    }

    UnderscoreBinding getUnderscoreBinding() {
        throw new IllegalStateException();
    }

    public JDefinedClass getSuperClass() {
        if (this.superClass == null) {
            return null;
        }
        return this.superClass.getClazz(ClassType.CLASS);
    }

    public JDefinedClass getSuperInterface() {
        if (this.superInterface == null) {
            return null;
        }
        return this.superInterface.getClazz(ClassType.INTERFACE);
    }

    public BIProperty getDefaultProperty() {
        return this.defaultProperty;
    }

    public boolean isJavaNamingConventionEnabled() {
        return this.isJavaNamingConventionEnabled;
    }

    public BISerializable getSerializable() {
        return this.serializable;
    }

    public boolean isGenerateElementClass() {
        return this.generateElementClass;
    }

    public boolean isGenerateMixedExtensions() {
        return this.generateMixedExtensions;
    }

    public boolean isChoiceContentPropertyEnabled() {
        return this.choiceContentProperty;
    }

    public int getDefaultEnumMemberSizeCap() {
        return this.defaultEnumMemberSizeCap;
    }

    public boolean isSimpleMode() {
        return this.simpleMode != null;
    }

    public boolean isRestrictionFreshType() {
        return this.treatRestrictionLikeNewType != null;
    }

    public EnumMemberMode getEnumMemberMode() {
        return this.generateEnumMemberName;
    }

    public boolean isSimpleTypeSubstitution() {
        return this.simpleTypeSubstitution;
    }

    public ImplStructureStrategy getCodeGenerationStrategy() {
        return this.codeGenerationStrategy;
    }

    public LocalScoping getFlattenClasses() {
        return this.flattenClasses;
    }

    public void errorCheck() {
        ErrorReceiver er = Ring.get(ErrorReceiver.class);
        for (QName n : this.enumBaseTypes) {
            XSSchemaSet xs = Ring.get(XSSchemaSet.class);
            XSSimpleType st = xs.getSimpleType(n.getNamespaceURI(), n.getLocalPart());
            if (st == null) {
                er.error(this.loc, Messages.ERR_UNDEFINED_SIMPLE_TYPE.format(n));
                continue;
            }
            if (SimpleTypeBuilder.canBeMappedToTypeSafeEnum(st)) continue;
            er.error(this.loc, Messages.ERR_CANNOT_BE_BOUND_TO_SIMPLETYPE.format(n));
        }
    }

    @XmlAttribute
    void setGenerateIsSetMethod(boolean b) {
        this.optionalProperty = b ? OptionalPropertyMode.ISSET : OptionalPropertyMode.WRAPPER;
    }

    @XmlAttribute(name="generateElementProperty")
    private void setGenerateElementPropertyStd(boolean value) {
        this.generateElementProperty = value;
    }

    @XmlElement(name="javaType")
    private void setGlobalConversions(GlobalStandardConversion[] convs) {
        for (GlobalStandardConversion u : convs) {
            this.globalConversions.put(u.xmlType, u);
        }
    }

    @XmlElement(name="javaType", namespace="http://java.sun.com/xml/ns/jaxb/xjc")
    private void setGlobalConversions2(GlobalVendorConversion[] convs) {
        for (GlobalVendorConversion u : convs) {
            this.globalConversions.put(u.xmlType, u);
        }
    }

    @XmlElement(name="serializable", namespace="http://java.sun.com/xml/ns/jaxb/xjc")
    void setXjcSerializable(BISerializable s) {
        this.serializable = s;
    }

    @Override
    public void onSetOwner() {
        super.onSetOwner();
        NameConverter nc = Ring.get(Model.class).options.getNameConverter();
        if (nc != null) {
            this.nameConverter = nc;
        }
    }

    @Override
    public void setParent(BindInfo parent) {
        super.setParent(parent);
        if (this.enumBaseTypes == null) {
            this.enumBaseTypes = Collections.singleton(new QName("http://www.w3.org/2001/XMLSchema", "string"));
        }
        this.defaultProperty = new BIProperty(this.getLocation(), null, null, null, this.collectionType, this.fixedAttributeAsConstantProperty, this.optionalProperty, this.generateElementProperty);
        this.defaultProperty.setParent(parent);
    }

    public void dispatchGlobalConversions(XSSchemaSet schema) {
        for (Map.Entry<QName, BIConversion> e : this.globalConversions.entrySet()) {
            QName name = e.getKey();
            BIConversion conv = e.getValue();
            XSSimpleType st = schema.getSimpleType(name.getNamespaceURI(), name.getLocalPart());
            if (st == null) {
                Ring.get(ErrorReceiver.class).error(this.getLocation(), Messages.ERR_UNDEFINED_SIMPLE_TYPE.format(name));
                continue;
            }
            this.getBuilder().getOrCreateBindInfo(st).addDecl(conv);
        }
    }

    public boolean canBeMappedToTypeSafeEnum(QName typeName) {
        return this.enumBaseTypes.contains(typeName);
    }

    public boolean canBeMappedToTypeSafeEnum(String nsUri, String localName) {
        return this.canBeMappedToTypeSafeEnum(new QName(nsUri, localName));
    }

    public boolean canBeMappedToTypeSafeEnum(XSDeclaration decl) {
        return this.canBeMappedToTypeSafeEnum(decl.getTargetNamespace(), decl.getName());
    }

    @Override
    public QName getName() {
        return NAME;
    }

    public boolean isEqual(BIGlobalBinding b) {
        boolean equal;
        boolean bl = equal = this.isJavaNamingConventionEnabled == b.isJavaNamingConventionEnabled && this.simpleTypeSubstitution == b.simpleTypeSubstitution && this.fixedAttributeAsConstantProperty == b.fixedAttributeAsConstantProperty && this.generateEnumMemberName == b.generateEnumMemberName && this.codeGenerationStrategy == b.codeGenerationStrategy && this.serializable == b.serializable && this.superClass == b.superClass && this.superInterface == b.superInterface && this.generateElementClass == b.generateElementClass && this.generateMixedExtensions == b.generateMixedExtensions && this.generateElementProperty == b.generateElementProperty && this.choiceContentProperty == b.choiceContentProperty && this.optionalProperty == b.optionalProperty && this.defaultEnumMemberSizeCap == b.defaultEnumMemberSizeCap && this.flattenClasses == b.flattenClasses;
        if (!equal) {
            return false;
        }
        return this.isEqual(this.nameConverter, b.nameConverter) && this.isEqual(this.noMarshaller, b.noMarshaller) && this.isEqual(this.noUnmarshaller, b.noUnmarshaller) && this.isEqual(this.noValidator, b.noValidator) && this.isEqual(this.noValidatingUnmarshaller, b.noValidatingUnmarshaller) && this.isEqual(this.typeSubstitution, b.typeSubstitution) && this.isEqual(this.simpleMode, b.simpleMode) && this.isEqual(this.enumBaseTypes, b.enumBaseTypes) && this.isEqual(this.treatRestrictionLikeNewType, b.treatRestrictionLikeNewType) && this.isEqual(this.globalConversions, b.globalConversions);
    }

    private boolean isEqual(Object a, Object b) {
        if (a != null) {
            return a.equals(b);
        }
        return b == null;
    }

    static final class ClassNameAdapter
    extends ReadOnlyAdapter<ClassNameBean, String> {
        ClassNameAdapter() {
        }

        @Override
        public String unmarshal(ClassNameBean bean) throws Exception {
            return bean.name;
        }
    }

    static final class ClassNameBean {
        @XmlAttribute(required=true)
        String name;
        @XmlTransient
        JDefinedClass clazz;

        ClassNameBean() {
        }

        JDefinedClass getClazz(ClassType t2) {
            if (this.clazz != null) {
                return this.clazz;
            }
            try {
                JCodeModel codeModel = Ring.get(JCodeModel.class);
                this.clazz = codeModel._class(this.name, t2);
                this.clazz.hide();
                return this.clazz;
            } catch (JClassAlreadyExistsException e) {
                return e.getExistingClass();
            }
        }
    }

    static final class GlobalStandardConversion
    extends BIConversion.User {
        @XmlAttribute
        QName xmlType;

        GlobalStandardConversion() {
        }

        public boolean equals(Object obj) {
            if (obj instanceof GlobalStandardConversion) {
                return ((GlobalStandardConversion)obj).xmlType.equals(this.xmlType);
            }
            return false;
        }

        public int hashCode() {
            int hash = 7;
            hash = 73 * hash + (this.xmlType != null ? this.xmlType.hashCode() : 0);
            return hash;
        }
    }

    static final class GlobalVendorConversion
    extends BIConversion.UserAdapter {
        @XmlAttribute
        QName xmlType;

        GlobalVendorConversion() {
        }

        public boolean equals(Object obj) {
            if (obj instanceof GlobalVendorConversion) {
                return ((GlobalVendorConversion)obj).xmlType.equals(this.xmlType);
            }
            return false;
        }

        public int hashCode() {
            int hash = 7;
            hash = 73 * hash + (this.xmlType != null ? this.xmlType.hashCode() : 0);
            return hash;
        }
    }

    private static final class TypeSubstitutionElement {
        @XmlAttribute
        String type;

        private TypeSubstitutionElement() {
        }
    }

    private static enum UnderscoreBinding {
        WORD_SEPARATOR(NameConverter.standard),
        CHAR_IN_WORD(NameConverter.jaxrpcCompatible);

        final NameConverter nc;

        private UnderscoreBinding(NameConverter nc) {
            this.nc = nc;
        }
    }
}

