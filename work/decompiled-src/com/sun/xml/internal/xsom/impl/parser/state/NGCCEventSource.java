/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser.state;

import com.sun.xml.internal.xsom.impl.parser.state.NGCCEventReceiver;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

public interface NGCCEventSource {
    public int replace(NGCCEventReceiver var1, NGCCEventReceiver var2);

    public void sendEnterElement(int var1, String var2, String var3, String var4, Attributes var5) throws SAXException;

    public void sendLeaveElement(int var1, String var2, String var3, String var4) throws SAXException;

    public void sendEnterAttribute(int var1, String var2, String var3, String var4) throws SAXException;

    public void sendLeaveAttribute(int var1, String var2, String var3, String var4) throws SAXException;

    public void sendText(int var1, String var2) throws SAXException;
}

