/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api;

import com.sun.codemodel.internal.JType;
import javax.xml.namespace.QName;

public interface Property {
    public String name();

    public JType type();

    public QName elementName();

    public QName rawName();
}

