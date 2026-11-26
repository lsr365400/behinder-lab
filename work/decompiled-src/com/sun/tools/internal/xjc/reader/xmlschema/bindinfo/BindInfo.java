/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.bindinfo;

import com.sun.tools.internal.xjc.SchemaCache;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CPluginCustomization;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.tools.internal.xjc.reader.xmlschema.BGMBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIClass;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIConversion;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIDeclaration;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIDom;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIEnum;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIEnumMember;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIFactoryMethod;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIGlobalBinding;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIInlineBinaryData;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIProperty;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BISchemaBinding;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIXDom;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIXPluginCustomization;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIXSubstitutable;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.DomHandlerEx;
import com.sun.xml.internal.bind.annotation.XmlLocation;
import com.sun.xml.internal.bind.marshaller.MinimumEscapeHandler;
import com.sun.xml.internal.xsom.XSComponent;
import java.io.FilterWriter;
import java.io.IOException;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAnyElement;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlMixed;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Element;
import org.xml.sax.Locator;

@XmlRootElement(namespace="http://www.w3.org/2001/XMLSchema", name="annotation")
@XmlType(namespace="http://www.w3.org/2001/XMLSchema", name="foobar")
public final class BindInfo
implements Iterable<BIDeclaration> {
    private BGMBuilder builder;
    @XmlLocation
    private Locator location;
    @XmlElement(namespace="http://www.w3.org/2001/XMLSchema")
    private Documentation documentation;
    private final List<BIDeclaration> decls = new ArrayList<BIDeclaration>();
    private XSComponent owner;
    public static final BindInfo empty = new BindInfo();
    private static volatile JAXBContext customizationContext;
    public static final SchemaCache bindingFileSchema;

    public boolean isPointless() {
        if (this.size() > 0) {
            return false;
        }
        return this.documentation == null || this.documentation.contents.isEmpty();
    }

    @XmlElement(namespace="http://www.w3.org/2001/XMLSchema")
    void setAppinfo(AppInfo aib) {
        aib.addTo(this);
    }

    public Locator getSourceLocation() {
        return this.location;
    }

    public void setOwner(BGMBuilder _builder, XSComponent _owner) {
        this.owner = _owner;
        this.builder = _builder;
        for (BIDeclaration d : this.decls) {
            d.onSetOwner();
        }
    }

    public XSComponent getOwner() {
        return this.owner;
    }

    public BGMBuilder getBuilder() {
        return this.builder;
    }

    public void addDecl(BIDeclaration decl) {
        if (decl == null) {
            throw new IllegalArgumentException();
        }
        decl.setParent(this);
        this.decls.add(decl);
    }

    public <T extends BIDeclaration> T get(Class<T> kind) {
        for (BIDeclaration decl : this.decls) {
            if (!kind.isInstance(decl)) continue;
            return (T)((BIDeclaration)kind.cast(decl));
        }
        return null;
    }

    public BIDeclaration[] getDecls() {
        return this.decls.toArray(new BIDeclaration[this.decls.size()]);
    }

    public String getDocumentation() {
        if (this.documentation == null || this.documentation.contents == null) {
            return null;
        }
        StringBuilder buf = new StringBuilder();
        for (Object c : this.documentation.contents) {
            if (c instanceof String) {
                buf.append(c.toString());
            }
            if (!(c instanceof Element)) continue;
            Transformer t2 = this.builder.getIdentityTransformer();
            StringWriter w = new StringWriter();
            try {
                FilterWriter fw = new FilterWriter(w){
                    char[] buf;
                    {
                        this.buf = new char[1];
                    }

                    @Override
                    public void write(int c) throws IOException {
                        this.buf[0] = (char)c;
                        this.write(this.buf, 0, 1);
                    }

                    @Override
                    public void write(char[] cbuf, int off, int len) throws IOException {
                        MinimumEscapeHandler.theInstance.escape(cbuf, off, len, false, this.out);
                    }

                    @Override
                    public void write(String str, int off, int len) throws IOException {
                        this.write(str.toCharArray(), off, len);
                    }
                };
                t2.transform(new DOMSource((Element)c), new StreamResult(fw));
            } catch (TransformerException e) {
                throw new Error(e);
            }
            buf.append("\n<pre>\n");
            buf.append(w);
            buf.append("\n</pre>\n");
        }
        return buf.toString();
    }

    public void absorb(BindInfo bi) {
        for (BIDeclaration d : bi) {
            d.setParent(this);
        }
        this.decls.addAll(bi.decls);
        if (this.documentation == null) {
            this.documentation = bi.documentation;
        } else {
            this.documentation.addAll(bi.documentation);
        }
    }

    public int size() {
        return this.decls.size();
    }

    public BIDeclaration get(int idx) {
        return this.decls.get(idx);
    }

    @Override
    public Iterator<BIDeclaration> iterator() {
        return this.decls.iterator();
    }

    public CCustomizations toCustomizationList() {
        CCustomizations r = null;
        for (BIDeclaration d : this) {
            if (!(d instanceof BIXPluginCustomization)) continue;
            BIXPluginCustomization pc = (BIXPluginCustomization)d;
            pc.markAsAcknowledged();
            if (!Ring.get(Model.class).options.pluginURIs.contains(pc.getName().getNamespaceURI())) continue;
            if (r == null) {
                r = new CCustomizations();
            }
            r.add(new CPluginCustomization(pc.element, pc.getLocation()));
        }
        if (r == null) {
            r = CCustomizations.EMPTY;
        }
        return new CCustomizations(r);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static JAXBContext getCustomizationContext() {
        try {
            if (customizationContext != null) return customizationContext;
            Class<BindInfo> clazz = BindInfo.class;
            synchronized (BindInfo.class) {
                if (customizationContext != null) return customizationContext;
                customizationContext = JAXBContext.newInstance(BindInfo.class, BIClass.class, BIConversion.User.class, BIConversion.UserAdapter.class, BIDom.class, BIFactoryMethod.class, BIInlineBinaryData.class, BIXDom.class, BIXSubstitutable.class, BIEnum.class, BIEnumMember.class, BIGlobalBinding.class, BIProperty.class, BISchemaBinding.class);
                // ** MonitorExit[var0] (shouldn't be in output)
                return customizationContext;
            }
        } catch (JAXBException e) {
            throw new AssertionError((Object)e);
        }
    }

    public static Unmarshaller getCustomizationUnmarshaller() {
        try {
            return BindInfo.getCustomizationContext().createUnmarshaller();
        } catch (JAXBException e) {
            throw new AssertionError((Object)e);
        }
    }

    static {
        bindingFileSchema = new SchemaCache(BindInfo.class.getResource("binding.xsd"));
    }

    private static final class AppInfo {
        @XmlAnyElement(lax=true, value=DomHandlerEx.class)
        List<Object> contents = new ArrayList<Object>();

        private AppInfo() {
        }

        public void addTo(BindInfo bi) {
            if (this.contents == null) {
                return;
            }
            for (Object o : this.contents) {
                if (o instanceof BIDeclaration) {
                    bi.addDecl((BIDeclaration)o);
                }
                if (!(o instanceof DomHandlerEx.DomAndLocation)) continue;
                DomHandlerEx.DomAndLocation e = (DomHandlerEx.DomAndLocation)o;
                String nsUri = e.element.getNamespaceURI();
                if (nsUri == null || nsUri.equals("") || nsUri.equals("http://www.w3.org/2001/XMLSchema")) continue;
                bi.addDecl(new BIXPluginCustomization(e.element, e.loc));
            }
        }
    }

    private static final class Documentation {
        @XmlAnyElement
        @XmlMixed
        List<Object> contents = new ArrayList<Object>();

        private Documentation() {
        }

        void addAll(Documentation rhs) {
            if (rhs == null) {
                return;
            }
            if (this.contents == null) {
                this.contents = new ArrayList<Object>();
            }
            if (!this.contents.isEmpty()) {
                this.contents.add("\n\n");
            }
            this.contents.addAll(rhs.contents);
        }
    }
}

