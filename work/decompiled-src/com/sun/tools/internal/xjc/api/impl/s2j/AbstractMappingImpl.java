/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api.impl.s2j;

import com.sun.tools.internal.xjc.api.Mapping;
import com.sun.tools.internal.xjc.api.Property;
import com.sun.tools.internal.xjc.api.impl.s2j.ElementAdapter;
import com.sun.tools.internal.xjc.api.impl.s2j.ElementCollectionAdapter;
import com.sun.tools.internal.xjc.api.impl.s2j.ElementSingleAdapter;
import com.sun.tools.internal.xjc.api.impl.s2j.JAXBModelImpl;
import com.sun.tools.internal.xjc.api.impl.s2j.PropertyImpl;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CElement;
import com.sun.tools.internal.xjc.model.CElementInfo;
import com.sun.tools.internal.xjc.model.CElementPropertyInfo;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.model.CReferencePropertyInfo;
import com.sun.tools.internal.xjc.model.CTypeRef;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.xml.internal.bind.v2.model.core.ClassInfo;
import com.sun.xml.internal.bind.v2.model.core.ReferencePropertyInfo;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSTerm;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.xml.namespace.QName;

abstract class AbstractMappingImpl<InfoT extends CElement>
implements Mapping {
    protected final JAXBModelImpl parent;
    protected final InfoT clazz;
    private List<Property> drilldown = null;
    private boolean drilldownComputed = false;

    protected AbstractMappingImpl(JAXBModelImpl parent, InfoT clazz) {
        this.parent = parent;
        this.clazz = clazz;
    }

    @Override
    public final QName getElement() {
        return this.clazz.getElementName();
    }

    public final String getClazz() {
        return ((NType)this.clazz.getType()).fullName();
    }

    @Override
    public final List<? extends Property> getWrapperStyleDrilldown() {
        if (!this.drilldownComputed) {
            this.drilldownComputed = true;
            this.drilldown = this.calcDrilldown();
        }
        return this.drilldown;
    }

    protected abstract List<Property> calcDrilldown();

    protected List<Property> buildDrilldown(CClassInfo typeBean) {
        List<Property> result;
        if (this.containingChoice(typeBean)) {
            return null;
        }
        CClassInfo bc = typeBean.getBaseClass();
        if (bc != null) {
            result = this.buildDrilldown(bc);
            if (result == null) {
                return null;
            }
        } else {
            result = new ArrayList<Property>();
        }
        for (CPropertyInfo p : typeBean.getProperties()) {
            if (p instanceof CElementPropertyInfo) {
                CElementPropertyInfo ep = (CElementPropertyInfo)p;
                List<CTypeRef> ref = ep.getTypes();
                if (ref.size() != 1) {
                    return null;
                }
                result.add(this.createPropertyImpl(ep, ref.get(0).getTagName()));
                continue;
            }
            if (p instanceof ReferencePropertyInfo) {
                CReferencePropertyInfo rp = (CReferencePropertyInfo)p;
                Set<CElement> elements = rp.getElements();
                if (elements.size() != 1) {
                    return null;
                }
                CElement ref = (CElement)elements.iterator().next();
                if (ref instanceof ClassInfo) {
                    result.add(this.createPropertyImpl(rp, ref.getElementName()));
                    continue;
                }
                CElementInfo eref = (CElementInfo)ref;
                if (!eref.getSubstitutionMembers().isEmpty()) {
                    return null;
                }
                ElementAdapter fr = rp.isCollection() ? new ElementCollectionAdapter(this.parent.outline.getField(rp), eref) : new ElementSingleAdapter(this.parent.outline.getField(rp), eref);
                result.add(new PropertyImpl(this, fr, eref.getElementName()));
                continue;
            }
            return null;
        }
        return result;
    }

    private boolean containingChoice(CClassInfo typeBean) {
        XSTerm term;
        XSModelGroup modelGroup;
        XSContentType contentType;
        XSParticle particle2;
        XSComponent component = typeBean.getSchemaComponent();
        if (component instanceof XSComplexType && (particle2 = (contentType = ((XSComplexType)component).getContentType()).asParticle()) != null && (modelGroup = (term = particle2.getTerm()).asModelGroup()) != null) {
            return modelGroup.getCompositor() == XSModelGroup.Compositor.CHOICE;
        }
        return false;
    }

    private Property createPropertyImpl(CPropertyInfo p, QName tagName) {
        return new PropertyImpl(this, this.parent.outline.getField(p), tagName);
    }
}

