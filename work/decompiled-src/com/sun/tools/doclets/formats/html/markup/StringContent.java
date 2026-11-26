/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html.markup;

import com.sun.tools.doclets.formats.html.markup.RawHtml;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.DocletAbortException;
import com.sun.tools.doclets.internal.toolkit.util.DocletConstants;
import java.io.IOException;
import java.io.Writer;

public class StringContent
extends Content {
    private StringBuilder stringContent = new StringBuilder();

    public StringContent() {
    }

    public StringContent(String string) {
        this.appendChars(string);
    }

    @Override
    public void addContent(Content content) {
        throw new DocletAbortException("not supported");
    }

    @Override
    public void addContent(String string) {
        this.appendChars(string);
    }

    @Override
    public boolean isEmpty() {
        return this.stringContent.length() == 0;
    }

    @Override
    public int charCount() {
        return RawHtml.charCount(this.stringContent.toString());
    }

    @Override
    public String toString() {
        return this.stringContent.toString();
    }

    @Override
    public boolean write(Writer writer, boolean bl) throws IOException {
        String string = this.stringContent.toString();
        writer.write(string);
        return string.endsWith(DocletConstants.NL);
    }

    private void appendChars(String string) {
        block5: for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            switch (c) {
                case '<': {
                    this.stringContent.append("&lt;");
                    continue block5;
                }
                case '>': {
                    this.stringContent.append("&gt;");
                    continue block5;
                }
                case '&': {
                    this.stringContent.append("&amp;");
                    continue block5;
                }
                default: {
                    this.stringContent.append(c);
                }
            }
        }
    }
}

