/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.bindinfo;

import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.AbstractDeclarationImpl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import javax.xml.namespace.QName;

@XmlRootElement(name="schemaBindings")
public final class BISchemaBinding
extends AbstractDeclarationImpl {
    @XmlElement
    private NameRules nameXmlTransform = new NameRules();
    @XmlElement(name="package")
    private PackageInfo packageInfo = new PackageInfo();
    @XmlAttribute(name="map")
    public boolean map = true;
    private static final NamingRule defaultNamingRule = new NamingRule("", "");
    public static final QName NAME = new QName("http://java.sun.com/xml/ns/jaxb", "schemaBinding");

    public String mangleClassName(String name, XSComponent cmp) {
        if (cmp instanceof XSType) {
            return this.nameXmlTransform.typeName.mangle(name);
        }
        if (cmp instanceof XSElementDecl) {
            return this.nameXmlTransform.elementName.mangle(name);
        }
        if (cmp instanceof XSAttributeDecl) {
            return this.nameXmlTransform.attributeName.mangle(name);
        }
        if (cmp instanceof XSModelGroup || cmp instanceof XSModelGroupDecl) {
            return this.nameXmlTransform.modelGroupName.mangle(name);
        }
        return name;
    }

    public String mangleAnonymousTypeClassName(String name) {
        return this.nameXmlTransform.anonymousTypeName.mangle(name);
    }

    public String getPackageName() {
        return this.packageInfo.name;
    }

    public String getJavadoc() {
        return this.packageInfo.javadoc;
    }

    @Override
    public QName getName() {
        return NAME;
    }

    static /* synthetic */ NamingRule access$000() {
        return defaultNamingRule;
    }

    @XmlType(propOrder={})
    private static final class NameRules {
        @XmlElement
        NamingRule typeName = BISchemaBinding.access$000();
        @XmlElement
        NamingRule elementName = BISchemaBinding.access$000();
        @XmlElement
        NamingRule attributeName = BISchemaBinding.access$000();
        @XmlElement
        NamingRule modelGroupName = BISchemaBinding.access$000();
        @XmlElement
        NamingRule anonymousTypeName = BISchemaBinding.access$000();

        private NameRules() {
        }
    }

    public static final class NamingRule {
        @XmlAttribute
        private String prefix = "";
        @XmlAttribute
        private String suffix = "";

        public NamingRule(String _prefix, String _suffix) {
            this.prefix = _prefix;
            this.suffix = _suffix;
        }

        public NamingRule() {
        }

        public String mangle(String originalName) {
            return this.prefix + originalName + this.suffix;
        }
    }

    private static final class PackageInfo {
        @XmlAttribute
        String name;
        @XmlElement
        String javadoc;

        private PackageInfo() {
        }
    }
}

