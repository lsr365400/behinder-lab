/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp;

public class JspException
extends Exception {
    private static final long serialVersionUID = -724329986255528641L;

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

    @Deprecated
    public Throwable getRootCause() {
        return this.getCause();
    }
}

