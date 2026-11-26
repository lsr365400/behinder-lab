/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.tools.internal.xjc.model.CAdapter;
import com.sun.tools.internal.xjc.model.CClass;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CElement;
import com.sun.tools.internal.xjc.model.CElementInfo;
import com.sun.tools.internal.xjc.model.CElementPropertyInfo;
import com.sun.tools.internal.xjc.model.CReferencePropertyInfo;
import com.sun.tools.internal.xjc.model.CTypeRef;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.model.Multiplicity;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.reader.RawTypeSet;
import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.tools.internal.xjc.reader.xmlschema.BGMBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ClassSelector;
import com.sun.tools.internal.xjc.reader.xmlschema.MultiplicityCounter;
import com.sun.tools.internal.xjc.reader.xmlschema.SimpleTypeBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIDom;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIGlobalBinding;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIXSubstitutable;
import com.sun.xml.internal.bind.v2.model.core.ID;
import com.sun.xml.internal.bind.v2.model.core.WildcardMode;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.visitor.XSTermVisitor;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.activation.MimeType;
import javax.xml.namespace.QName;

public class RawTypeSetBuilder
implements XSTermVisitor {
    private final Set<QName> elementNames = new LinkedHashSet<QName>();
    private final Set<RawTypeSet.Ref> refs = new LinkedHashSet<RawTypeSet.Ref>();
    protected final BGMBuilder builder = Ring.get(BGMBuilder.class);

    public static RawTypeSet build(XSParticle p, boolean optional) {
        RawTypeSetBuilder rtsb = new RawTypeSetBuilder();
        rtsb.particle(p);
        Multiplicity mul = MultiplicityCounter.theInstance.particle(p);
        if (optional) {
            mul = mul.makeOptional();
        }
        return new RawTypeSet(rtsb.refs, mul);
    }

    public Set<RawTypeSet.Ref> getRefs() {
        return this.refs;
    }

    private void particle(XSParticle p) {
        BIDom dom = this.builder.getLocalDomCustomization(p);
        if (dom != null) {
            dom.markAsAcknowledged();
            this.refs.add(new WildcardRef(WildcardMode.SKIP));
        } else {
            p.getTerm().visit(this);
        }
    }

    @Override
    public void wildcard(XSWildcard wc) {
        this.refs.add(new WildcardRef(wc));
    }

    @Override
    public void modelGroupDecl(XSModelGroupDecl decl) {
        this.modelGroup(decl.getModelGroup());
    }

    @Override
    public void modelGroup(XSModelGroup group2) {
        for (XSParticle p : group2.getChildren()) {
            this.particle(p);
        }
    }

    @Override
    public void elementDecl(XSElementDecl decl) {
        QName n = BGMBuilder.getName(decl);
        if (this.elementNames.add(n)) {
            CElement elementBean = Ring.get(ClassSelector.class).bindToType(decl, null);
            if (elementBean == null) {
                this.refs.add(new XmlTypeRef(decl));
            } else if (elementBean instanceof CClass) {
                this.refs.add(new CClassRef(decl, (CClass)elementBean));
            } else {
                this.refs.add(new CElementInfoRef(decl, (CElementInfo)elementBean));
            }
        }
    }

    public static final class CClassRef
    extends RawTypeSet.Ref {
        public final CClass target;
        public final XSElementDecl decl;

        CClassRef(XSElementDecl decl, CClass target) {
            this.decl = decl;
            this.target = target;
        }

        @Override
        protected CTypeRef toTypeRef(CElementPropertyInfo ep) {
            return new CTypeRef(this.target, this.decl);
        }

        @Override
        protected void toElementRef(CReferencePropertyInfo prop) {
            prop.getElements().add(this.target);
        }

        @Override
        protected RawTypeSet.Mode canBeType(RawTypeSet parent) {
            if (this.decl.getSubstitutables().size() > 1) {
                return RawTypeSet.Mode.MUST_BE_REFERENCE;
            }
            return RawTypeSet.Mode.SHOULD_BE_TYPEREF;
        }

        @Override
        protected boolean isListOfValues() {
            return false;
        }

        @Override
        protected ID id() {
            return ID.NONE;
        }
    }

    public final class CElementInfoRef
    extends RawTypeSet.Ref {
        public final CElementInfo target;
        public final XSElementDecl decl;

        CElementInfoRef(XSElementDecl decl, CElementInfo target) {
            this.decl = decl;
            this.target = target;
        }

        @Override
        protected CTypeRef toTypeRef(CElementPropertyInfo ep) {
            assert (!this.target.isCollection());
            CAdapter a = this.target.getProperty().getAdapter();
            if (a != null && ep != null) {
                ep.setAdapter(a);
            }
            return new CTypeRef(this.target.getContentType(), this.decl);
        }

        @Override
        protected void toElementRef(CReferencePropertyInfo prop) {
            prop.getElements().add(this.target);
        }

        @Override
        protected RawTypeSet.Mode canBeType(RawTypeSet parent) {
            if (this.decl.getSubstitutables().size() > 1) {
                return RawTypeSet.Mode.MUST_BE_REFERENCE;
            }
            BIXSubstitutable subst = RawTypeSetBuilder.this.builder.getBindInfo(this.decl).get(BIXSubstitutable.class);
            if (subst != null) {
                subst.markAsAcknowledged();
                return RawTypeSet.Mode.MUST_BE_REFERENCE;
            }
            CElementPropertyInfo p = this.target.getProperty();
            if (!(parent.refs.size() <= 1 && parent.mul.isAtMostOnce() || p.id() == ID.NONE)) {
                return RawTypeSet.Mode.MUST_BE_REFERENCE;
            }
            if (parent.refs.size() > 1 && p.getAdapter() != null) {
                return RawTypeSet.Mode.MUST_BE_REFERENCE;
            }
            if (this.target.hasClass()) {
                return RawTypeSet.Mode.CAN_BE_TYPEREF;
            }
            return RawTypeSet.Mode.SHOULD_BE_TYPEREF;
        }

        @Override
        protected boolean isListOfValues() {
            return this.target.getProperty().isValueList();
        }

        @Override
        protected ID id() {
            return this.target.getProperty().id();
        }

        @Override
        protected MimeType getExpectedMimeType() {
            return this.target.getProperty().getExpectedMimeType();
        }
    }

    public static final class WildcardRef
    extends RawTypeSet.Ref {
        private final WildcardMode mode;

        WildcardRef(XSWildcard wildcard) {
            this.mode = WildcardRef.getMode(wildcard);
        }

        WildcardRef(WildcardMode mode) {
            this.mode = mode;
        }

        private static WildcardMode getMode(XSWildcard wildcard) {
            switch (wildcard.getMode()) {
                case 1: {
                    return WildcardMode.LAX;
                }
                case 2: {
                    return WildcardMode.STRICT;
                }
                case 3: {
                    return WildcardMode.SKIP;
                }
            }
            throw new IllegalStateException();
        }

        @Override
        protected CTypeRef toTypeRef(CElementPropertyInfo ep) {
            throw new IllegalStateException();
        }

        @Override
        protected void toElementRef(CReferencePropertyInfo prop) {
            prop.setWildcard(this.mode);
        }

        @Override
        protected RawTypeSet.Mode canBeType(RawTypeSet parent) {
            return RawTypeSet.Mode.MUST_BE_REFERENCE;
        }

        @Override
        protected boolean isListOfValues() {
            return false;
        }

        @Override
        protected ID id() {
            return ID.NONE;
        }
    }

    public static final class XmlTypeRef
    extends RawTypeSet.Ref {
        private final XSElementDecl decl;
        private final TypeUse target;

        public XmlTypeRef(XSElementDecl decl) {
            this.decl = decl;
            SimpleTypeBuilder stb = Ring.get(SimpleTypeBuilder.class);
            stb.refererStack.push(decl);
            TypeUse r = Ring.get(ClassSelector.class).bindToType(decl.getType(), (XSComponent)decl);
            stb.refererStack.pop();
            this.target = r;
        }

        @Override
        protected CTypeRef toTypeRef(CElementPropertyInfo ep) {
            if (ep != null && this.target.getAdapterUse() != null) {
                ep.setAdapter(this.target.getAdapterUse());
            }
            return new CTypeRef(this.target.getInfo(), this.decl);
        }

        @Override
        protected void toElementRef(CReferencePropertyInfo prop) {
            CClassInfo scope = Ring.get(ClassSelector.class).getCurrentBean();
            Model model = Ring.get(Model.class);
            CCustomizations custs = Ring.get(BGMBuilder.class).getBindInfo(this.decl).toCustomizationList();
            if (this.target instanceof CClassInfo && Ring.get(BIGlobalBinding.class).isSimpleMode()) {
                CClassInfo bean = new CClassInfo(model, scope, model.getNameConverter().toClassName(this.decl.getName()), this.decl.getLocator(), null, BGMBuilder.getName(this.decl), (XSComponent)this.decl, custs);
                bean.setBaseClass((CClassInfo)this.target);
                prop.getElements().add(bean);
            } else {
                CElementInfo e = new CElementInfo(model, BGMBuilder.getName(this.decl), scope, this.target, this.decl.getDefaultValue(), this.decl, custs, this.decl.getLocator());
                prop.getElements().add(e);
            }
        }

        @Override
        protected RawTypeSet.Mode canBeType(RawTypeSet parent) {
            if (!(parent.refs.size() <= 1 && parent.mul.isAtMostOnce() || this.target.idUse() == ID.NONE)) {
                return RawTypeSet.Mode.MUST_BE_REFERENCE;
            }
            if (parent.refs.size() > 1 && this.target.getAdapterUse() != null) {
                return RawTypeSet.Mode.MUST_BE_REFERENCE;
            }
            if (this.decl.isNillable() && parent.mul.isOptional()) {
                return RawTypeSet.Mode.CAN_BE_TYPEREF;
            }
            return RawTypeSet.Mode.SHOULD_BE_TYPEREF;
        }

        @Override
        protected boolean isListOfValues() {
            return this.target.isCollection();
        }

        @Override
        protected ID id() {
            return this.target.idUse();
        }

        @Override
        protected MimeType getExpectedMimeType() {
            return this.target.getExpectedMimeType();
        }
    }
}

