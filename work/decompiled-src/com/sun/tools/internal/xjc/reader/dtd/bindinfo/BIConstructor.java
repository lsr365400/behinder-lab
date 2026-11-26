/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.dtd.bindinfo;

import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.DOMLocator;
import com.sun.tools.internal.xjc.reader.dtd.bindinfo.DOMUtil;
import java.util.ArrayList;
import java.util.StringTokenizer;
import org.w3c.dom.Element;
import org.xml.sax.Locator;

public class BIConstructor {
    private final Element dom;
    private final String[] properties;

    BIConstructor(Element _node) {
        this.dom = _node;
        StringTokenizer tokens = new StringTokenizer(DOMUtil.getAttribute(_node, "properties"));
        ArrayList<String> vec = new ArrayList<String>();
        while (tokens.hasMoreTokens()) {
            vec.add(tokens.nextToken());
        }
        this.properties = vec.toArray(new String[0]);
        if (this.properties.length == 0) {
            throw new AssertionError((Object)"this error should be catched by the validator");
        }
    }

    public void createDeclaration(CClassInfo cls) {
        cls.addConstructor(this.properties);
    }

    public Locator getSourceLocation() {
        return DOMLocator.getLocationInfo(this.dom);
    }
}

