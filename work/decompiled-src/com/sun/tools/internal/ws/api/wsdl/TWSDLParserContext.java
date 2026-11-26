/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.api.wsdl;

import org.w3c.dom.Element;
import org.xml.sax.Locator;

public interface TWSDLParserContext {
    public void push();

    public void pop();

    public String getNamespaceURI(String var1);

    public Iterable<String> getPrefixes();

    public String getDefaultNamespaceURI();

    public void registerNamespaces(Element var1);

    public Locator getLocation(Element var1);
}

