/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html.markup;

import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.DocletAbortException;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;

public class HtmlDocument
extends Content {
    private List<Content> docContent = new ArrayList<Content>();

    public HtmlDocument(Content content, Content content2, Content content3) {
        this.addContent(HtmlDocument.nullCheck(content));
        this.addContent(HtmlDocument.nullCheck(content2));
        this.addContent(HtmlDocument.nullCheck(content3));
    }

    public HtmlDocument(Content content, Content content2) {
        this.addContent(HtmlDocument.nullCheck(content));
        this.addContent(HtmlDocument.nullCheck(content2));
    }

    @Override
    public final void addContent(Content content) {
        if (content.isValid()) {
            this.docContent.add(content);
        }
    }

    @Override
    public void addContent(String string) {
        throw new DocletAbortException("not supported");
    }

    @Override
    public boolean isEmpty() {
        return this.docContent.isEmpty();
    }

    @Override
    public boolean write(Writer writer, boolean bl) throws IOException {
        for (Content content : this.docContent) {
            bl = content.write(writer, bl);
        }
        return bl;
    }
}

