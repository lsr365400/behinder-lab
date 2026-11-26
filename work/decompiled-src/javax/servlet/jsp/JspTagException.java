/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.jsp;

import javax.servlet.jsp.JspException;

public class JspTagException
extends JspException {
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

