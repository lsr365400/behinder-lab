/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html.markup;

import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.DocletAbortException;
import com.sun.tools.doclets.internal.toolkit.util.DocletConstants;
import java.io.IOException;
import java.io.Writer;

public class Comment
extends Content {
    private String commentText;

    public Comment(String string) {
        this.commentText = Comment.nullCheck(string);
    }

    @Override
    public void addContent(Content content) {
        throw new DocletAbortException("not supported");
    }

    @Override
    public void addContent(String string) {
        throw new DocletAbortException("not supported");
    }

    @Override
    public boolean isEmpty() {
        return this.commentText.isEmpty();
    }

    @Override
    public boolean write(Writer writer, boolean bl) throws IOException {
        if (!bl) {
            writer.write(DocletConstants.NL);
        }
        writer.write("<!-- ");
        writer.write(this.commentText);
        writer.write(" -->" + DocletConstants.NL);
        return true;
    }
}

