/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp.tagext;

import jakarta.servlet.jsp.JspWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;

public abstract class BodyContent
extends JspWriter {
    private JspWriter enclosingWriter;

    protected BodyContent(JspWriter e) {
        super(-2, false);
        this.enclosingWriter = e;
    }

    @Override
    public void flush() throws IOException {
        throw new IOException("Illegal to flush within a custom tag");
    }

    public void clearBody() {
        try {
            this.clear();
        } catch (IOException ex) {
            throw new Error("internal error!;");
        }
    }

    public abstract Reader getReader();

    public abstract String getString();

    public abstract void writeOut(Writer var1) throws IOException;

    public JspWriter getEnclosingWriter() {
        return this.enclosingWriter;
    }
}

