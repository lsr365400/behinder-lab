/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.addon.code_injector;

import com.sun.tools.internal.xjc.Options;
import com.sun.tools.internal.xjc.Plugin;
import com.sun.tools.internal.xjc.model.CPluginCustomization;
import com.sun.tools.internal.xjc.outline.ClassOutline;
import com.sun.tools.internal.xjc.outline.Outline;
import com.sun.tools.internal.xjc.util.DOMUtils;
import java.util.Collections;
import java.util.List;
import org.xml.sax.ErrorHandler;

public class PluginImpl
extends Plugin {
    @Override
    public String getOptionName() {
        return "Xinject-code";
    }

    @Override
    public List<String> getCustomizationURIs() {
        return Collections.singletonList("http://jaxb.dev.java.net/plugin/code-injector");
    }

    @Override
    public boolean isCustomizationTagName(String nsUri, String localName) {
        return nsUri.equals("http://jaxb.dev.java.net/plugin/code-injector") && localName.equals("code");
    }

    @Override
    public String getUsage() {
        return "  -Xinject-code      :  inject specified Java code fragments into the generated code";
    }

    @Override
    public boolean run(Outline model, Options opt, ErrorHandler errorHandler) {
        for (ClassOutline classOutline : model.getClasses()) {
            CPluginCustomization c = classOutline.target.getCustomizations().find("http://jaxb.dev.java.net/plugin/code-injector", "code");
            if (c == null) continue;
            c.markAsAcknowledged();
            String codeFragment = DOMUtils.getElementText(c.element);
            classOutline.implClass.direct(codeFragment);
        }
        return true;
    }
}

