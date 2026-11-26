/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp;

import jakarta.servlet.jsp.JspException;

public class JspTagException
extends JspException {
    private static final long serialVersionUID = 1546743964929435607L;

    public JspTagException(String msg) {
        super(msg);
    }

    public JspTagException() {
    }

    public JspTagException(String message, Throwable rootCause) {
        super(message, rootCause);
    }

    public JspTagException(Throwable rootCause) {
        super(rootCause);
    }
}

