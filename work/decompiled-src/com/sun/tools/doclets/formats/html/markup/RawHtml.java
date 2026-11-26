/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html.markup;

import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.DocletAbortException;
import com.sun.tools.doclets.internal.toolkit.util.DocletConstants;
import java.io.IOException;
import java.io.Writer;

public class RawHtml
extends Content {
    private String rawHtmlContent;
    public static final Content nbsp = new RawHtml("&nbsp;");

    public RawHtml(String string) {
        this.rawHtmlContent = RawHtml.nullCheck(string);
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
        return this.rawHtmlContent.isEmpty();
    }

    @Override
    public String toString() {
        return this.rawHtmlContent;
    }

    @Override
    public int charCount() {
        return RawHtml.charCount(this.rawHtmlContent);
    }

    static int charCount(String string) {
        State state = State.TEXT;
        int n = 0;
        block17: for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            switch (state) {
                case TEXT: {
                    switch (c) {
                        case '<': {
                            state = State.TAG;
                            continue block17;
                        }
                        case '&': {
                            state = State.ENTITY;
                            ++n;
                            continue block17;
                        }
                    }
                    ++n;
                    continue block17;
                }
                case ENTITY: {
                    if (Character.isLetterOrDigit(c)) continue block17;
                    state = State.TEXT;
                    continue block17;
                }
                case TAG: {
                    switch (c) {
                        case '\"': {
                            state = State.STRING;
                            break;
                        }
                        case '>': {
                            state = State.TEXT;
                        }
                    }
                    continue block17;
                }
                case STRING: {
                    switch (c) {
                        case '\"': {
                            state = State.TAG;
                        }
                    }
                }
            }
        }
        return n;
    }

    @Override
    public boolean write(Writer writer, boolean bl) throws IOException {
        writer.write(this.rawHtmlContent);
        return this.rawHtmlContent.endsWith(DocletConstants.NL);
    }

    private static enum State {
        TEXT,
        ENTITY,
        TAG,
        STRING;

    }
}

