/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp;

import jakarta.servlet.jsp.JspException;

public class SkipPageException
extends JspException {
    private static final long serialVersionUID = -7223157500637139188L;

    public SkipPageException() {
    }

    public SkipPageException(String message) {
        super(message);
    }

    public SkipPageException(String message, Throwable rootCause) {
        super(message, rootCause);
    }

    public SkipPageException(Throwable rootCause) {
        super(rootCause);
    }
}

