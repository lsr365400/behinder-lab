/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.dtd.bindinfo;

import com.sun.tools.internal.xjc.reader.dtd.bindinfo.DOMUtil;
import org.w3c.dom.Element;
import org.xml.sax.Locator;

class DOMLocator {
    private static final String locationNamespace = "http://www.sun.com/xmlns/jaxb/dom-location";
    private static final String systemId = "systemid";
    private static final String column = "column";
    private static final String line = "line";

    DOMLocator() {
    }

    public static void setLocationInfo(Element e, Locator loc) {
        e.setAttributeNS(locationNamespace, "loc:systemid", loc.getSystemId());
        e.setAttributeNS(locationNamespace, "loc:column", Integer.toString(loc.getLineNumber()));
        e.setAttributeNS(locationNamespace, "loc:line", Integer.toString(loc.getColumnNumber()));
    }

    public static Locator getLocationInfo(final Element e) {
        if (DOMUtil.getAttribute(e, locationNamespace, systemId) == null) {
            return null;
        }
        return new Locator(){

            @Override
            public int getLineNumber() {
                return Integer.parseInt(DOMUtil.getAttribute(e, DOMLocator.locationNamespace, DOMLocator.line));
            }

            @Override
            public int getColumnNumber() {
                return Integer.parseInt(DOMUtil.getAttribute(e, DOMLocator.locationNamespace, DOMLocator.column));
            }

            @Override
            public String getSystemId() {
                return DOMUtil.getAttribute(e, DOMLocator.locationNamespace, DOMLocator.systemId);
            }

            @Override
            public String getPublicId() {
                return null;
            }
        };
    }
}

