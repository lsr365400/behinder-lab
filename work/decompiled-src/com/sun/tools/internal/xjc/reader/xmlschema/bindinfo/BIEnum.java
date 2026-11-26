/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.bindinfo;

import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.AbstractDeclarationImpl;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIEnumMember;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BindInfo;
import java.util.HashMap;
import java.util.Map;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.namespace.QName;

@XmlRootElement(name="typesafeEnumClass")
public final class BIEnum
extends AbstractDeclarationImpl {
    @XmlAttribute(name="map")
    private boolean map = true;
    @XmlAttribute(name="name")
    public String className = null;
    @XmlAttribute(name="ref")
    public String ref;
    @XmlElement
    public final String javadoc;
    @XmlTransient
    public final Map<String, BIEnumMember> members = new HashMap<String, BIEnumMember>();
    public static final QName NAME = new QName("http://java.sun.com/xml/ns/jaxb", "enum");

    public BIEnum() {
        this.javadoc = null;
    }

    public boolean isMapped() {
        return this.map;
    }

    @Override
    public QName getName() {
        return NAME;
    }

    @Override
    public void setParent(BindInfo p) {
        super.setParent(p);
        for (BIEnumMember mem : this.members.values()) {
            mem.setParent(p);
        }
        if (this.ref != null) {
            this.markAsAcknowledged();
        }
    }

    @XmlElement(name="typesafeEnumMember")
    private void setMembers(BIEnumMember2[] mems) {
        for (BIEnumMember2 e : mems) {
            this.members.put(e.value, e);
        }
    }

    static class BIEnumMember2
    extends BIEnumMember {
        @XmlAttribute(required=true)
        String value;

        BIEnumMember2() {
        }
    }
}

