/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.tools.doclets.internal.toolkit.taglets.BasePropertyTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;

public class PropertySetterTaglet
extends BasePropertyTaglet {
    public PropertySetterTaglet() {
        this.name = "propertySetter";
    }

    @Override
    String getText(TagletWriter tagletWriter) {
        return tagletWriter.configuration().getText("doclet.PropertySetter");
    }
}

