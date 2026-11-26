/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JPackage;
import com.sun.tools.internal.xjc.ErrorReceiver;
import com.sun.tools.internal.xjc.Options;
import com.sun.tools.internal.xjc.Plugin;
import com.sun.tools.internal.xjc.api.ClassNameAllocator;
import com.sun.tools.internal.xjc.generator.bean.BeanGenerator;
import com.sun.tools.internal.xjc.generator.bean.ImplStructureStrategy;
import com.sun.tools.internal.xjc.model.AutoClassNameAllocator;
import com.sun.tools.internal.xjc.model.CArrayInfo;
import com.sun.tools.internal.xjc.model.CBuiltinLeafInfo;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CClassInfoParent;
import com.sun.tools.internal.xjc.model.CCustomizable;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CElementInfo;
import com.sun.tools.internal.xjc.model.CEnumLeafInfo;
import com.sun.tools.internal.xjc.model.CNonElement;
import com.sun.tools.internal.xjc.model.CPluginCustomization;
import com.sun.tools.internal.xjc.model.ClassNameAllocatorWrapper;
import com.sun.tools.internal.xjc.model.SymbolSpace;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.tools.internal.xjc.model.nav.NavigatorImpl;
import com.sun.tools.internal.xjc.outline.Outline;
import com.sun.tools.internal.xjc.reader.xmlschema.Messages;
import com.sun.tools.internal.xjc.util.ErrorReceiverFilter;
import com.sun.xml.internal.bind.api.impl.NameConverter;
import com.sun.xml.internal.bind.v2.model.core.Ref;
import com.sun.xml.internal.bind.v2.model.core.TypeInfoSet;
import com.sun.xml.internal.bind.v2.model.nav.Navigator;
import com.sun.xml.internal.bind.v2.util.FlattenIterator;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSSchemaSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlNsForm;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.namespace.QName;
import javax.xml.transform.Result;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.LocatorImpl;

public final class Model
implements TypeInfoSet<NType, NClass, Void, Void>,
CCustomizable {
    private final Map<NClass, CClassInfo> beans = new LinkedHashMap<NClass, CClassInfo>();
    private final Map<NClass, CEnumLeafInfo> enums = new LinkedHashMap<NClass, CEnumLeafInfo>();
    private final Map<NClass, Map<QName, CElementInfo>> elementMappings = new HashMap<NClass, Map<QName, CElementInfo>>();
    private final Iterable<? extends CElementInfo> allElements = new Iterable<CElementInfo>(){

        @Override
        public Iterator<CElementInfo> iterator() {
            return new FlattenIterator<CElementInfo>(Model.this.elementMappings.values());
        }
    };
    private final Map<QName, TypeUse> typeUses = new LinkedHashMap<QName, TypeUse>();
    private NameConverter nameConverter;
    CCustomizations customizations;
    private boolean packageLevelAnnotations = true;
    public final XSSchemaSet schemaComponent;
    private CCustomizations gloablCustomizations = new CCustomizations();
    @XmlTransient
    public final JCodeModel codeModel;
    public final Options options;
    @XmlAttribute
    public boolean serializable;
    @XmlAttribute
    public Long serialVersionUID;
    @XmlTransient
    public JClass rootClass;
    @XmlTransient
    public JClass rootInterface;
    public ImplStructureStrategy strategy = ImplStructureStrategy.BEAN_ONLY;
    final ClassNameAllocatorWrapper allocator;
    @XmlTransient
    public final SymbolSpace defaultSymbolSpace;
    private final Map<String, SymbolSpace> symbolSpaces = new HashMap<String, SymbolSpace>();
    private final Map<JPackage, CClassInfoParent.Package> cache = new HashMap<JPackage, CClassInfoParent.Package>();
    static final Locator EMPTY_LOCATOR;

    public Model(Options opts, JCodeModel cm, NameConverter nc, ClassNameAllocator allocator, XSSchemaSet schemaComponent) {
        this.options = opts;
        this.codeModel = cm;
        this.nameConverter = nc;
        this.defaultSymbolSpace = new SymbolSpace(this.codeModel);
        this.defaultSymbolSpace.setType(this.codeModel.ref(Object.class));
        this.elementMappings.put(null, new HashMap());
        if (opts.automaticNameConflictResolution) {
            allocator = new AutoClassNameAllocator(allocator);
        }
        this.allocator = new ClassNameAllocatorWrapper(allocator);
        this.schemaComponent = schemaComponent;
        this.gloablCustomizations.setParent(this, this);
    }

    public void setNameConverter(NameConverter nameConverter) {
        assert (this.nameConverter == null);
        assert (nameConverter != null);
        this.nameConverter = nameConverter;
    }

    public final NameConverter getNameConverter() {
        return this.nameConverter;
    }

    public boolean isPackageLevelAnnotations() {
        return this.packageLevelAnnotations;
    }

    public void setPackageLevelAnnotations(boolean packageLevelAnnotations) {
        this.packageLevelAnnotations = packageLevelAnnotations;
    }

    public SymbolSpace getSymbolSpace(String name) {
        SymbolSpace ss = this.symbolSpaces.get(name);
        if (ss == null) {
            ss = new SymbolSpace(this.codeModel);
            this.symbolSpaces.put(name, ss);
        }
        return ss;
    }

    public Outline generateCode(Options opt, ErrorReceiver receiver) {
        ErrorReceiverFilter ehf = new ErrorReceiverFilter(receiver);
        Outline o = BeanGenerator.generate(this, ehf);
        try {
            for (Plugin ma : opt.activePlugins) {
                ma.run(o, opt, ehf);
            }
        } catch (SAXException e) {
            return null;
        }
        HashSet<CCustomizations> check2 = new HashSet<CCustomizations>();
        CCustomizations c = this.customizations;
        while (c != null) {
            if (!check2.add(c)) {
                throw new AssertionError();
            }
            for (CPluginCustomization p : c) {
                if (p.isAcknowledged()) continue;
                ehf.error(p.locator, Messages.format("UnusedCustomizationChecker.UnacknolwedgedCustomization", p.element.getNodeName()));
                ehf.error(c.getOwner().getLocator(), Messages.format("UnusedCustomizationChecker.UnacknolwedgedCustomization.Relevant", new Object[0]));
            }
            c = c.next;
        }
        if (ehf.hadError()) {
            o = null;
        }
        return o;
    }

    public final Map<QName, CClassInfo> createTopLevelBindings() {
        HashMap<QName, CClassInfo> r = new HashMap<QName, CClassInfo>();
        for (CClassInfo b : this.beans().values()) {
            if (!b.isElement()) continue;
            r.put(b.getElementName(), b);
        }
        return r;
    }

    @Override
    public Navigator<NType, NClass, Void, Void> getNavigator() {
        return NavigatorImpl.theInstance;
    }

    public CNonElement getTypeInfo(NType type) {
        CBuiltinLeafInfo leaf = CBuiltinLeafInfo.LEAVES.get(type);
        if (leaf != null) {
            return leaf;
        }
        return this.getClassInfo(this.getNavigator().asDecl(type));
    }

    public CBuiltinLeafInfo getAnyTypeInfo() {
        return CBuiltinLeafInfo.ANYTYPE;
    }

    public CNonElement getTypeInfo(Ref<NType, NClass> ref) {
        assert (!ref.valueList);
        return this.getTypeInfo((NType)ref.type);
    }

    @Override
    public Map<NClass, CClassInfo> beans() {
        return this.beans;
    }

    @Override
    public Map<NClass, CEnumLeafInfo> enums() {
        return this.enums;
    }

    public Map<QName, TypeUse> typeUses() {
        return this.typeUses;
    }

    @Override
    public Map<NType, ? extends CArrayInfo> arrays() {
        return Collections.emptyMap();
    }

    @Override
    public Map<NType, ? extends CBuiltinLeafInfo> builtins() {
        return CBuiltinLeafInfo.LEAVES;
    }

    public CClassInfo getClassInfo(NClass t2) {
        return this.beans.get(t2);
    }

    public CElementInfo getElementInfo(NClass scope, QName name) {
        CElementInfo r;
        Map<QName, CElementInfo> m = this.elementMappings.get(scope);
        if (m != null && (r = m.get(name)) != null) {
            return r;
        }
        return this.elementMappings.get(null).get(name);
    }

    @Override
    public Map<QName, CElementInfo> getElementMappings(NClass scope) {
        return this.elementMappings.get(scope);
    }

    @Override
    public Iterable<? extends CElementInfo> getAllElements() {
        return this.allElements;
    }

    @Override
    public XSComponent getSchemaComponent() {
        return null;
    }

    @Override
    public Locator getLocator() {
        LocatorImpl r = new LocatorImpl();
        r.setLineNumber(-1);
        r.setColumnNumber(-1);
        return r;
    }

    @Override
    public CCustomizations getCustomizations() {
        return this.gloablCustomizations;
    }

    @Override
    public Map<String, String> getXmlNs(String namespaceUri) {
        return Collections.emptyMap();
    }

    @Override
    public Map<String, String> getSchemaLocations() {
        return Collections.emptyMap();
    }

    @Override
    public XmlNsForm getElementFormDefault(String nsUri) {
        throw new UnsupportedOperationException();
    }

    @Override
    public XmlNsForm getAttributeFormDefault(String nsUri) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void dump(Result out) {
        throw new UnsupportedOperationException();
    }

    void add(CEnumLeafInfo e) {
        this.enums.put(e.getClazz(), e);
    }

    void add(CClassInfo ci) {
        this.beans.put(ci.getClazz(), ci);
    }

    void add(CElementInfo ei) {
        Map<QName, CElementInfo> m;
        NClass clazz = null;
        if (ei.getScope() != null) {
            clazz = ei.getScope().getClazz();
        }
        if ((m = this.elementMappings.get(clazz)) == null) {
            m = new HashMap<QName, CElementInfo>();
            this.elementMappings.put(clazz, m);
        }
        m.put(ei.getElementName(), ei);
    }

    public CClassInfoParent.Package getPackage(JPackage pkg) {
        CClassInfoParent.Package r = this.cache.get(pkg);
        if (r == null) {
            r = new CClassInfoParent.Package(pkg);
            this.cache.put(pkg, r);
        }
        return r;
    }

    static {
        LocatorImpl l = new LocatorImpl();
        l.setColumnNumber(-1);
        l.setLineNumber(-1);
        EMPTY_LOCATOR = l;
    }
}

