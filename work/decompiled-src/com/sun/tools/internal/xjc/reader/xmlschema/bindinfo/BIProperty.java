/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.bindinfo;

import com.sun.codemodel.internal.JJavaName;
import com.sun.codemodel.internal.JType;
import com.sun.tools.internal.xjc.ErrorReceiver;
import com.sun.tools.internal.xjc.generator.bean.field.FieldRenderer;
import com.sun.tools.internal.xjc.generator.bean.field.FieldRendererFactory;
import com.sun.tools.internal.xjc.generator.bean.field.IsSetFieldRenderer;
import com.sun.tools.internal.xjc.model.CAttributePropertyInfo;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CElementPropertyInfo;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.model.CReferencePropertyInfo;
import com.sun.tools.internal.xjc.model.CValuePropertyInfo;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.reader.RawTypeSet;
import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.tools.internal.xjc.reader.TypeUtil;
import com.sun.tools.internal.xjc.reader.xmlschema.BGMBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.AbstractDeclarationImpl;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIConversion;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIDeclaration;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIGlobalBinding;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIInlineBinaryData;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BindInfo;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.CollectionTypeAttribute;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.Messages;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.OptionalPropertyMode;
import com.sun.xml.internal.bind.api.impl.NameConverter;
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
import com.sun.xml.internal.xsom.util.XSFinder;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import java.util.Collection;
import java.util.Collections;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementRef;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

@XmlRootElement(name="property")
public final class BIProperty
extends AbstractDeclarationImpl {
    @XmlAttribute
    private String name = null;
    @XmlElement
    private String javadoc = null;
    @XmlElement
    private BaseTypeBean baseType = null;
    @XmlAttribute
    private boolean generateFailFastSetterMethod = false;
    @XmlAttribute
    private CollectionTypeAttribute collectionType = null;
    @XmlAttribute
    private OptionalPropertyMode optionalProperty = null;
    @XmlAttribute
    private Boolean generateElementProperty = null;
    @XmlAttribute(name="fixedAttributeAsConstantProperty")
    private Boolean isConstantProperty;
    private final XSFinder hasFixedValue = new XSFinder(){

        @Override
        public Boolean attributeDecl(XSAttributeDecl decl) {
            return decl.getFixedValue() != null;
        }

        @Override
        public Boolean attributeUse(XSAttributeUse use) {
            return use.getFixedValue() != null;
        }

        @Override
        public Boolean schema(XSSchema s) {
            return true;
        }
    };
    private static final XSFunction<XSComponent> defaultCustomizationFinder = new XSFunction<XSComponent>(){

        @Override
        public XSComponent attributeUse(XSAttributeUse use) {
            return use.getDecl();
        }

        @Override
        public XSComponent particle(XSParticle particle2) {
            return particle2.getTerm();
        }

        @Override
        public XSComponent schema(XSSchema schema) {
            return null;
        }

        @Override
        public XSComponent attributeDecl(XSAttributeDecl decl) {
            return decl.getOwnerSchema();
        }

        @Override
        public XSComponent wildcard(XSWildcard wc) {
            return wc.getOwnerSchema();
        }

        @Override
        public XSComponent modelGroupDecl(XSModelGroupDecl decl) {
            return decl.getOwnerSchema();
        }

        @Override
        public XSComponent modelGroup(XSModelGroup group2) {
            return group2.getOwnerSchema();
        }

        @Override
        public XSComponent elementDecl(XSElementDecl decl) {
            return decl.getOwnerSchema();
        }

        @Override
        public XSComponent complexType(XSComplexType type) {
            return type.getOwnerSchema();
        }

        @Override
        public XSComponent simpleType(XSSimpleType st) {
            return st.getOwnerSchema();
        }

        @Override
        public XSComponent attGroupDecl(XSAttGroupDecl decl) {
            throw new IllegalStateException();
        }

        @Override
        public XSComponent empty(XSContentType empty) {
            throw new IllegalStateException();
        }

        @Override
        public XSComponent annotation(XSAnnotation xsAnnotation) {
            throw new IllegalStateException();
        }

        @Override
        public XSComponent facet(XSFacet xsFacet) {
            throw new IllegalStateException();
        }

        @Override
        public XSComponent notation(XSNotation xsNotation) {
            throw new IllegalStateException();
        }

        @Override
        public XSComponent identityConstraint(XSIdentityConstraint x) {
            throw new IllegalStateException();
        }

        @Override
        public XSComponent xpath(XSXPath xsxPath) {
            throw new IllegalStateException();
        }
    };
    public static final QName NAME = new QName("http://java.sun.com/xml/ns/jaxb", "property");

    public BIProperty(Locator loc, String _propName, String _javadoc, BaseTypeBean _baseType, CollectionTypeAttribute collectionType, Boolean isConst, OptionalPropertyMode optionalProperty, Boolean genElemProp) {
        super(loc);
        this.name = _propName;
        this.javadoc = _javadoc;
        this.baseType = _baseType;
        this.collectionType = collectionType;
        this.isConstantProperty = isConst;
        this.optionalProperty = optionalProperty;
        this.generateElementProperty = genElemProp;
    }

    protected BIProperty() {
    }

    @Override
    public Collection<BIDeclaration> getChildren() {
        BIConversion conv = this.getConv();
        if (conv == null) {
            return super.getChildren();
        }
        return Collections.singleton(conv);
    }

    @Override
    public void setParent(BindInfo parent) {
        super.setParent(parent);
        if (this.baseType != null && this.baseType.conv != null) {
            this.baseType.conv.setParent(parent);
        }
    }

    public String getPropertyName(boolean forConstant) {
        if (this.name != null) {
            BIGlobalBinding gb = this.getBuilder().getGlobalBinding();
            NameConverter nc = this.getBuilder().model.getNameConverter();
            if (gb.isJavaNamingConventionEnabled() && !forConstant) {
                return nc.toPropertyName(this.name);
            }
            return this.name;
        }
        BIProperty next = this.getDefault();
        if (next != null) {
            return next.getPropertyName(forConstant);
        }
        return null;
    }

    public String getJavadoc() {
        return this.javadoc;
    }

    public JType getBaseType() {
        if (this.baseType != null && this.baseType.name != null) {
            return TypeUtil.getType(this.getCodeModel(), this.baseType.name, Ring.get(ErrorReceiver.class), this.getLocation());
        }
        BIProperty next = this.getDefault();
        if (next != null) {
            return next.getBaseType();
        }
        return null;
    }

    CollectionTypeAttribute getCollectionType() {
        if (this.collectionType != null) {
            return this.collectionType;
        }
        return this.getDefault().getCollectionType();
    }

    @XmlAttribute
    void setGenerateIsSetMethod(boolean b) {
        this.optionalProperty = b ? OptionalPropertyMode.ISSET : OptionalPropertyMode.WRAPPER;
    }

    public OptionalPropertyMode getOptionalPropertyMode() {
        if (this.optionalProperty != null) {
            return this.optionalProperty;
        }
        return this.getDefault().getOptionalPropertyMode();
    }

    private Boolean generateElementProperty() {
        if (this.generateElementProperty != null) {
            return this.generateElementProperty;
        }
        BIProperty next = this.getDefault();
        if (next != null) {
            return next.generateElementProperty();
        }
        return null;
    }

    public boolean isConstantProperty() {
        if (this.isConstantProperty != null) {
            return this.isConstantProperty;
        }
        BIProperty next = this.getDefault();
        if (next != null) {
            return next.isConstantProperty();
        }
        throw new AssertionError();
    }

    public CValuePropertyInfo createValueProperty(String defaultName, boolean forConstant, XSComponent source2, TypeUse tu, QName typeName) {
        this.markAsAcknowledged();
        this.constantPropertyErrorCheck();
        String name = this.getPropertyName(forConstant);
        if (name == null) {
            name = defaultName;
            if (tu.isCollection() && this.getBuilder().getGlobalBinding().isSimpleMode()) {
                name = JJavaName.getPluralForm(name);
            }
        }
        CValuePropertyInfo prop = this.wrapUp(new CValuePropertyInfo(name, source2, this.getCustomizations(source2), source2.getLocator(), tu, typeName), source2);
        BIInlineBinaryData.handle(source2, prop);
        return prop;
    }

    public CAttributePropertyInfo createAttributeProperty(XSAttributeUse use, TypeUse tu) {
        boolean forConstant = BIProperty.getCustomization(use).isConstantProperty() && use.getFixedValue() != null;
        String name = this.getPropertyName(forConstant);
        if (name == null) {
            NameConverter conv = this.getBuilder().getNameConverter();
            name = forConstant ? conv.toConstantName(use.getDecl().getName()) : conv.toPropertyName(use.getDecl().getName());
            if (tu.isCollection() && this.getBuilder().getGlobalBinding().isSimpleMode()) {
                name = JJavaName.getPluralForm(name);
            }
        }
        this.markAsAcknowledged();
        this.constantPropertyErrorCheck();
        return this.wrapUp(new CAttributePropertyInfo(name, use, this.getCustomizations(use), use.getLocator(), BGMBuilder.getName(use.getDecl()), tu, BGMBuilder.getName(use.getDecl().getType()), use.isRequired()), use);
    }

    public CElementPropertyInfo createElementProperty(String defaultName, boolean forConstant, XSParticle source2, RawTypeSet types) {
        if (!types.refs.isEmpty()) {
            this.markAsAcknowledged();
        }
        this.constantPropertyErrorCheck();
        String name = this.getPropertyName(forConstant);
        if (name == null) {
            name = defaultName;
        }
        CElementPropertyInfo prop = this.wrapUp(new CElementPropertyInfo(name, types.getCollectionMode(), types.id(), types.getExpectedMimeType(), source2, this.getCustomizations(source2), source2.getLocator(), types.isRequired()), source2);
        types.addTo(prop);
        BIInlineBinaryData.handle(source2.getTerm(), prop);
        return prop;
    }

    public CReferencePropertyInfo createDummyExtendedMixedReferenceProperty(String defaultName, XSComponent source2, RawTypeSet types) {
        return this.createReferenceProperty(defaultName, false, source2, types, true, true, false, true);
    }

    public CReferencePropertyInfo createContentExtendedMixedReferenceProperty(String defaultName, XSComponent source2, RawTypeSet types) {
        return this.createReferenceProperty(defaultName, false, source2, types, true, false, true, true);
    }

    public CReferencePropertyInfo createReferenceProperty(String defaultName, boolean forConstant, XSComponent source2, RawTypeSet types, boolean isMixed, boolean dummy, boolean content, boolean isMixedExtended) {
        if (types == null) {
            content = true;
        } else if (!types.refs.isEmpty()) {
            this.markAsAcknowledged();
        }
        this.constantPropertyErrorCheck();
        String name = this.getPropertyName(forConstant);
        if (name == null) {
            name = defaultName;
        }
        CReferencePropertyInfo prop = this.wrapUp(new CReferencePropertyInfo(name, types == null ? true : types.getCollectionMode().isRepeated() || isMixed, types == null ? false : types.isRequired(), isMixed, source2, this.getCustomizations(source2), source2.getLocator(), dummy, content, isMixedExtended), source2);
        if (types != null) {
            types.addTo(prop);
        }
        BIInlineBinaryData.handle(source2, prop);
        return prop;
    }

    public CPropertyInfo createElementOrReferenceProperty(String defaultName, boolean forConstant, XSParticle source2, RawTypeSet types) {
        boolean generateRef;
        switch (types.canBeTypeRefs) {
            case CAN_BE_TYPEREF: 
            case SHOULD_BE_TYPEREF: {
                Boolean b = this.generateElementProperty();
                if (b == null) {
                    generateRef = types.canBeTypeRefs == RawTypeSet.Mode.CAN_BE_TYPEREF;
                    break;
                }
                generateRef = b;
                break;
            }
            case MUST_BE_REFERENCE: {
                generateRef = true;
                break;
            }
            default: {
                throw new AssertionError();
            }
        }
        if (generateRef) {
            return this.createReferenceProperty(defaultName, forConstant, source2, types, false, false, false, false);
        }
        return this.createElementProperty(defaultName, forConstant, source2, types);
    }

    private <T extends CPropertyInfo> T wrapUp(T prop, XSComponent source2) {
        FieldRenderer r;
        OptionalPropertyMode opm;
        block9: {
            FieldRendererFactory frf;
            block10: {
                block8: {
                    prop.javadoc = BIProperty.concat(this.javadoc, this.getBuilder().getBindInfo(source2).getDocumentation());
                    if (prop.javadoc == null) {
                        prop.javadoc = "";
                    }
                    opm = this.getOptionalPropertyMode();
                    if (!prop.isCollection()) break block8;
                    CollectionTypeAttribute ct = this.getCollectionType();
                    r = ct.get(this.getBuilder().model);
                    break block9;
                }
                frf = this.getBuilder().fieldRendererFactory;
                if (!prop.isOptionalPrimitive()) break block10;
                switch (opm) {
                    case PRIMITIVE: {
                        r = frf.getRequiredUnboxed();
                        break block9;
                    }
                    case WRAPPER: {
                        r = frf.getSingle();
                        break block9;
                    }
                    case ISSET: {
                        r = frf.getSinglePrimitiveAccess();
                        break block9;
                    }
                    default: {
                        throw new Error();
                    }
                }
            }
            r = frf.getDefault();
        }
        if (opm == OptionalPropertyMode.ISSET) {
            r = new IsSetFieldRenderer(r, prop.isOptionalPrimitive() || prop.isCollection(), true);
        }
        prop.realization = r;
        JType bt = this.getBaseType();
        if (bt != null) {
            prop.baseType = bt;
        }
        return prop;
    }

    private CCustomizations getCustomizations(XSComponent src) {
        return this.getBuilder().getBindInfo(src).toCustomizationList();
    }

    private CCustomizations getCustomizations(XSComponent ... src) {
        CCustomizations c = null;
        for (XSComponent s : src) {
            CCustomizations r = this.getCustomizations(s);
            c = c == null ? r : CCustomizations.merge(c, r);
        }
        return c;
    }

    private CCustomizations getCustomizations(XSAttributeUse src) {
        if (src.getDecl().isLocal()) {
            return this.getCustomizations(src, src.getDecl());
        }
        return this.getCustomizations((XSComponent)src);
    }

    private CCustomizations getCustomizations(XSParticle src) {
        XSElementDecl xed;
        if (src.getTerm().isElementDecl() && (xed = src.getTerm().asElementDecl()).isGlobal()) {
            return this.getCustomizations((XSComponent)src);
        }
        return this.getCustomizations(src, src.getTerm());
    }

    @Override
    public void markAsAcknowledged() {
        if (this.isAcknowledged()) {
            return;
        }
        super.markAsAcknowledged();
        BIProperty def = this.getDefault();
        if (def != null) {
            def.markAsAcknowledged();
        }
    }

    private void constantPropertyErrorCheck() {
        if (this.isConstantProperty != null && this.getOwner() != null && !this.hasFixedValue.find(this.getOwner())) {
            Ring.get(ErrorReceiver.class).error(this.getLocation(), Messages.ERR_ILLEGAL_FIXEDATTR.format(new Object[0]));
            this.isConstantProperty = null;
        }
    }

    protected BIProperty getDefault() {
        if (this.getOwner() == null) {
            return null;
        }
        BIProperty next = BIProperty.getDefault(this.getBuilder(), this.getOwner());
        if (next == this) {
            return null;
        }
        return next;
    }

    private static BIProperty getDefault(BGMBuilder builder, XSComponent c) {
        while (c != null) {
            BIProperty prop;
            if ((c = c.apply(defaultCustomizationFinder)) == null || (prop = builder.getBindInfo(c).get(BIProperty.class)) == null) continue;
            return prop;
        }
        return builder.getGlobalBinding().getDefaultProperty();
    }

    public static BIProperty getCustomization(XSComponent c) {
        BIProperty prop;
        BGMBuilder builder = Ring.get(BGMBuilder.class);
        if (c != null && (prop = builder.getBindInfo(c).get(BIProperty.class)) != null) {
            return prop;
        }
        return BIProperty.getDefault(builder, c);
    }

    private static String concat(String s1, String s2) {
        if (s1 == null) {
            return s2;
        }
        if (s2 == null) {
            return s1;
        }
        return s1 + "\n\n" + s2;
    }

    @Override
    public QName getName() {
        return NAME;
    }

    public BIConversion getConv() {
        if (this.baseType != null) {
            return this.baseType.conv;
        }
        return null;
    }

    private static final class BaseTypeBean {
        @XmlElementRef
        BIConversion conv;
        @XmlAttribute
        String name;

        private BaseTypeBean() {
        }
    }
}

