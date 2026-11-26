/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.Doc;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.BaseTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;

public class DeprecatedTaglet
extends BaseTaglet {
    public DeprecatedTaglet() {
        this.name = "deprecated";
    }

    @Override
    public Content getTagletOutput(Doc doc, TagletWriter tagletWriter) {
        return tagletWriter.deprecatedTagOutput(doc);
    }
}

