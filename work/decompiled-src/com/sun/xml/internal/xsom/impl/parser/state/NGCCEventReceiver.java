/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public interface NGCCEventReceiver {
    public void enterElement(String var1, String var2, String var3, Attributes var4) throws SAXException;

    public void leaveElement(String var1, String var2, String var3) throws SAXException;

    public void text(String var1) throws SAXException;

    public void enterAttribute(String var1, String var2, String var3) throws SAXException;

    public void leaveAttribute(String var1, String var2, String var3) throws SAXException;
}

