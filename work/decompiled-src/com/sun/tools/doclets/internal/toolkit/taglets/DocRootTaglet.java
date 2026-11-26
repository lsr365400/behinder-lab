/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.Tag;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.BaseInlineTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;

public class DocRootTaglet
extends BaseInlineTaglet {
    public DocRootTaglet() {
        this.name = "docRoot";
    }

    @Override
    public Content getTagletOutput(Tag tag, TagletWriter tagletWriter) {
        return tagletWriter.getDocRootOutput();
    }
}

