/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.bindinfo;

import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.AbstractDeclarationImpl;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.namespace.QName;

@XmlRootElement(name="typesafeEnumMember")
public class BIEnumMember
extends AbstractDeclarationImpl {
    @XmlAttribute
    public final String name;
    @XmlElement
    public final String javadoc;
    public static final QName NAME = new QName("http://java.sun.com/xml/ns/jaxb", "typesafeEnumMember");

    protected BIEnumMember() {
        this.name = null;
        this.javadoc = null;
    }

    @Override
    public QName getName() {
        return NAME;
    }
}

