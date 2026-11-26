/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.bindinfo;

import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIDom;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name="dom", namespace="http://java.sun.com/xml/ns/jaxb/xjc")
public class BIXDom
extends BIDom {
    @XmlAttribute
    String type = "w3c";
}

