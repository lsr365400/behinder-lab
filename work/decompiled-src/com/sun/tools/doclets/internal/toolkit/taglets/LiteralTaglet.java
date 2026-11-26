/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.Tag;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.BaseInlineTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.Taglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;
import java.util.Map;

public class LiteralTaglet
extends BaseInlineTaglet {
    private static final String NAME = "literal";

    public static void register(Map<String, Taglet> map) {
        map.remove(NAME);
        map.put(NAME, new LiteralTaglet());
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public Content getTagletOutput(Tag tag, TagletWriter tagletWriter) {
        return tagletWriter.literalTagOutput(tag);
    }
}

