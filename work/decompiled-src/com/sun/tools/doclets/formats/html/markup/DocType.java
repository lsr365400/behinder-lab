/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html.markup;

import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.DocletAbortException;
import com.sun.tools.doclets.internal.toolkit.util.DocletConstants;
import java.io.IOException;
import java.io.Writer;

public class DocType
extends Content {
    private String docType;
    public static final DocType TRANSITIONAL = new DocType("Transitional", "http://www.w3.org/TR/html4/loose.dtd");
    public static final DocType FRAMESET = new DocType("Frameset", "http://www.w3.org/TR/html4/frameset.dtd");

    private DocType(String string, String string2) {
        this.docType = "<!DOCTYPE HTML PUBLIC \"-//W3C//DTD HTML 4.01 " + string + "//EN\" \"" + string2 + "\">" + DocletConstants.NL;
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
        return this.docType.length() == 0;
    }

    @Override
    public boolean write(Writer writer, boolean bl) throws IOException {
        writer.write(this.docType);
        return true;
    }
}

