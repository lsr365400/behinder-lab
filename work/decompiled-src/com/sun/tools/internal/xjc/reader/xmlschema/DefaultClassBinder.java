/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.codemodel.internal.JJavaName;
import com.sun.codemodel.internal.JPackage;
import com.sun.istack.internal.NotNull;
import com.sun.istack.internal.Nullable;
import com.sun.tools.internal.xjc.ErrorReceiver;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CClassInfoParent;
import com.sun.tools.internal.xjc.model.CClassRef;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CElement;
import com.sun.tools.internal.xjc.model.CElementInfo;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.tools.internal.xjc.reader.xmlschema.BGMBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ClassBinder;
import com.sun.tools.internal.xjc.reader.xmlschema.ClassSelector;
import com.sun.tools.internal.xjc.reader.xmlschema.Messages;
import com.sun.tools.internal.xjc.reader.xmlschema.SimpleTypeBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIClass;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIGlobalBinding;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BISchemaBinding;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIXSubstitutable;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BindInfo;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.ComplexTypeBindingMode;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.ComplexTypeFieldBuilder;
import com.sun.xml.internal.xsom.XSAnnotation;
import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSDeclaration;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSNotation;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSSchema;
import com.sun.xml.internal.xsom.XSSchemaSet;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.XSXPath;
import java.util.Set;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

final class DefaultClassBinder
implements ClassBinder {
    private final SimpleTypeBuilder stb = Ring.get(SimpleTypeBuilder.class);
    private final Model model = Ring.get(Model.class);
    protected final BGMBuilder builder = Ring.get(BGMBuilder.class);
    protected final ClassSelector selector = Ring.get(ClassSelector.class);
    protected final XSSchemaSet schemas = Ring.get(XSSchemaSet.class);

    DefaultClassBinder() {
    }

    @Override
    public CElement attGroupDecl(XSAttGroupDecl decl) {
        return this.allow(decl, decl.getName());
    }

    @Override
    public CElement attributeDecl(XSAttributeDecl decl) {
        return this.allow(decl, decl.getName());
    }

    @Override
    public CElement modelGroup(XSModelGroup mgroup) {
        return this.never();
    }

    @Override
    public CElement modelGroupDecl(XSModelGroupDecl decl) {
        return this.never();
    }

    @Override
    public CElement complexType(XSComplexType type) {
        String className;
        CClassInfoParent scope;
        CElement ci = this.allow(type, type.getName());
        if (ci != null) {
            return ci;
        }
        BindInfo bi = this.builder.getBindInfo(type);
        if (type.isGlobal()) {
            XSElementDecl referer;
            QName tagName = null;
            String className2 = this.deriveName(type);
            Locator loc = type.getLocator();
            if (this.getGlobalBinding().isSimpleMode() && (referer = this.getSoleElementReferer(type)) != null && this.isCollapsable(referer)) {
                tagName = BGMBuilder.getName(referer);
                className2 = this.deriveName(referer);
                loc = referer.getLocator();
            }
            JPackage pkg = this.selector.getPackage(type.getTargetNamespace());
            return new CClassInfo(this.model, pkg, className2, loc, this.getTypeName(type), tagName, (XSComponent)type, bi.toCustomizationList());
        }
        XSElementDecl element = type.getScope();
        if (element.isGlobal() && this.isCollapsable(element)) {
            if (this.builder.getBindInfo(element).get(BIClass.class) != null) {
                return null;
            }
            return new CClassInfo(this.model, this.selector.getClassScope(), this.deriveName(element), element.getLocator(), null, BGMBuilder.getName(element), (XSComponent)element, bi.toCustomizationList());
        }
        CElement parentType = this.selector.isBound(element, type);
        if (parentType != null && parentType instanceof CElementInfo && ((CElementInfo)parentType).hasClass()) {
            scope = (CElementInfo)parentType;
            className = "Type";
        } else {
            className = this.builder.getNameConverter().toClassName(element.getName());
            BISchemaBinding sb = this.builder.getBindInfo(type.getOwnerSchema()).get(BISchemaBinding.class);
            if (sb != null) {
                className = sb.mangleAnonymousTypeClassName(className);
            }
            scope = this.selector.getClassScope();
        }
        return new CClassInfo(this.model, scope, className, type.getLocator(), null, null, (XSComponent)type, bi.toCustomizationList());
    }

    private QName getTypeName(XSComplexType type) {
        if (type.getRedefinedBy() != null) {
            return null;
        }
        return BGMBuilder.getName(type);
    }

    private boolean isCollapsable(XSElementDecl decl) {
        XSElementDecl referer;
        XSType type = decl.getType();
        if (!type.isComplexType()) {
            return false;
        }
        if (decl.getSubstitutables().size() > 1 || decl.getSubstAffiliation() != null) {
            return false;
        }
        if (decl.isNillable()) {
            return false;
        }
        BIXSubstitutable bixSubstitutable = this.builder.getBindInfo(decl).get(BIXSubstitutable.class);
        if (bixSubstitutable != null) {
            bixSubstitutable.markAsAcknowledged();
            return false;
        }
        if (this.getGlobalBinding().isSimpleMode() && decl.isGlobal() && (referer = this.getSoleElementReferer(decl.getType())) != null) {
            assert (referer == decl);
            return true;
        }
        return type.isLocal() && type.isComplexType();
    }

    @Nullable
    private XSElementDecl getSoleElementReferer(@NotNull XSType t2) {
        Set<XSComponent> referer = this.builder.getReferer(t2);
        XSElementDecl sole = null;
        for (XSComponent r : referer) {
            if (r instanceof XSElementDecl) {
                XSElementDecl x = (XSElementDecl)r;
                if (!x.isGlobal()) continue;
                if (sole == null) {
                    sole = x;
                    continue;
                }
                return null;
            }
            return null;
        }
        return sole;
    }

    @Override
    public CElement elementDecl(XSElementDecl decl) {
        XSElementDecl top;
        CElement r = this.allow(decl, decl.getName());
        if (r == null) {
            QName tagName = BGMBuilder.getName(decl);
            CCustomizations custs = this.builder.getBindInfo(decl).toCustomizationList();
            if (decl.isGlobal()) {
                if (this.isCollapsable(decl)) {
                    return this.selector.bindToType(decl.getType().asComplexType(), decl, true);
                }
                String className = null;
                if (this.getGlobalBinding().isGenerateElementClass()) {
                    className = this.deriveName(decl);
                }
                CElementInfo cei = new CElementInfo(this.model, tagName, this.selector.getClassScope(), className, custs, decl.getLocator());
                this.selector.boundElements.put(decl, cei);
                this.stb.refererStack.push(decl);
                cei.initContentType(this.selector.bindToType(decl.getType(), (XSComponent)decl), decl, decl.getDefaultValue());
                this.stb.refererStack.pop();
                r = cei;
            }
        }
        if ((top = decl.getSubstAffiliation()) != null) {
            CElement topci = this.selector.bindToType(top, (XSComponent)decl);
            if (r instanceof CClassInfo && topci instanceof CClassInfo) {
                ((CClassInfo)r).setBaseClass((CClassInfo)topci);
            }
            if (r instanceof CElementInfo && topci instanceof CElementInfo) {
                ((CElementInfo)r).setSubstitutionHead((CElementInfo)topci);
            }
        }
        return r;
    }

    @Override
    public CClassInfo empty(XSContentType ct) {
        return null;
    }

    @Override
    public CClassInfo identityConstraint(XSIdentityConstraint xsIdentityConstraint) {
        return this.never();
    }

    @Override
    public CClassInfo xpath(XSXPath xsxPath) {
        return this.never();
    }

    @Override
    public CClassInfo attributeUse(XSAttributeUse use) {
        return this.never();
    }

    @Override
    public CElement simpleType(XSSimpleType type) {
        CElement c = this.allow(type, type.getName());
        if (c != null) {
            return c;
        }
        if (this.getGlobalBinding().isSimpleTypeSubstitution() && type.isGlobal()) {
            return new CClassInfo(this.model, this.selector.getClassScope(), this.deriveName(type), type.getLocator(), BGMBuilder.getName(type), null, (XSComponent)type, null);
        }
        return this.never();
    }

    @Override
    public CClassInfo particle(XSParticle particle2) {
        return this.never();
    }

    @Override
    public CClassInfo wildcard(XSWildcard wc) {
        return this.never();
    }

    @Override
    public CClassInfo annotation(XSAnnotation annon) {
        assert (false);
        return null;
    }

    @Override
    public CClassInfo notation(XSNotation not) {
        assert (false);
        return null;
    }

    @Override
    public CClassInfo facet(XSFacet decl) {
        assert (false);
        return null;
    }

    @Override
    public CClassInfo schema(XSSchema schema) {
        assert (false);
        return null;
    }

    private CClassInfo never() {
        return null;
    }

    private CElement allow(XSComponent component, String defaultBaseName) {
        String implClass;
        XSElementDecl e;
        String clsName;
        BIClass decl = null;
        if (component instanceof XSComplexType) {
            XSType complexType2 = (XSType)component;
            BIClass lastFoundRecursiveBiClass = null;
            if (complexType2.getName() != null) {
                while (!this.schemas.getAnyType().equals(complexType2)) {
                    BindInfo bindInfo = this.builder.getBindInfo(complexType2);
                    BIClass biClass = bindInfo.get(BIClass.class);
                    if (biClass != null && "true".equals(biClass.getRecursive())) {
                        lastFoundRecursiveBiClass = biClass;
                    }
                    complexType2 = complexType2.getBaseType();
                }
            }
            decl = lastFoundRecursiveBiClass;
        }
        BindInfo bindInfo = this.builder.getBindInfo(component);
        if (decl == null && (decl = bindInfo.get(BIClass.class)) == null) {
            return null;
        }
        decl.markAsAcknowledged();
        String ref = decl.getExistingClassRef();
        if (ref != null) {
            if (!JJavaName.isFullyQualifiedClassName(ref)) {
                Ring.get(ErrorReceiver.class).error(decl.getLocation(), Messages.format("ClassSelector.IncorrectClassName", ref));
            } else {
                if (component instanceof XSComplexType) {
                    Ring.get(ComplexTypeFieldBuilder.class).recordBindingMode((XSComplexType)component, ComplexTypeBindingMode.NORMAL);
                }
                return new CClassRef(this.model, component, decl, bindInfo.toCustomizationList());
            }
        }
        if ((clsName = decl.getClassName()) == null) {
            if (defaultBaseName == null) {
                Ring.get(ErrorReceiver.class).error(decl.getLocation(), Messages.format("ClassSelector.ClassNameIsRequired", new Object[0]));
                defaultBaseName = "undefined" + component.hashCode();
            }
            clsName = this.builder.deriveName(defaultBaseName, component);
        } else if (!JJavaName.isJavaIdentifier(clsName)) {
            Ring.get(ErrorReceiver.class).error(decl.getLocation(), Messages.format("ClassSelector.IncorrectClassName", clsName));
            clsName = "Undefined" + component.hashCode();
        }
        QName typeName = null;
        QName elementName = null;
        if (component instanceof XSType) {
            XSType t2 = (XSType)component;
            typeName = BGMBuilder.getName(t2);
        }
        if (component instanceof XSElementDecl) {
            e = (XSElementDecl)component;
            elementName = BGMBuilder.getName(e);
        }
        if (component instanceof XSElementDecl && !this.isCollapsable((XSElementDecl)component)) {
            e = (XSElementDecl)component;
            CElementInfo cei = new CElementInfo(this.model, elementName, this.selector.getClassScope(), clsName, bindInfo.toCustomizationList(), decl.getLocation());
            this.selector.boundElements.put(e, cei);
            this.stb.refererStack.push(component);
            cei.initContentType(this.selector.bindToType(e.getType(), (XSComponent)e), e, e.getDefaultValue());
            this.stb.refererStack.pop();
            return cei;
        }
        CClassInfo bt = new CClassInfo(this.model, this.selector.getClassScope(), clsName, decl.getLocation(), typeName, elementName, component, bindInfo.toCustomizationList());
        if (decl.getJavadoc() != null) {
            bt.javadoc = decl.getJavadoc() + "\n\n";
        }
        if ((implClass = decl.getUserSpecifiedImplClass()) != null) {
            bt.setUserSpecifiedImplClass(implClass);
        }
        return bt;
    }

    private BIGlobalBinding getGlobalBinding() {
        return this.builder.getGlobalBinding();
    }

    private String deriveName(XSDeclaration comp) {
        return this.builder.deriveName(comp.getName(), comp);
    }

    private String deriveName(XSComplexType comp) {
        String seed = this.builder.deriveName(comp.getName(), comp);
        for (int cnt = comp.getRedefinedCount(); cnt > 0; --cnt) {
            seed = "Original" + seed;
        }
        return seed;
    }
}

