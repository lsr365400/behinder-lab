/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.jsp;

public class JspException
extends Exception {
    public JspException() {
    }

    public JspException(String msg) {
        super(msg);
    }

    public JspException(String message, Throwable cause) {
        super(message, cause);
    }

    public JspException(Throwable cause) {
        super(cause);
    }

    public Throwable getRootCause() {
        return this.getCause();
    }
}

