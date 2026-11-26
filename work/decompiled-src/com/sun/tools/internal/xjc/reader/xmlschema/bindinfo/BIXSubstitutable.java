/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.bindinfo;

import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.AbstractDeclarationImpl;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.namespace.QName;

@XmlRootElement(name="substitutable", namespace="http://java.sun.com/xml/ns/jaxb/xjc")
public final class BIXSubstitutable
extends AbstractDeclarationImpl {
    public static final QName NAME = new QName("http://java.sun.com/xml/ns/jaxb/xjc", "substitutable");

    @Override
    public final QName getName() {
        return NAME;
    }
}

