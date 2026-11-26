/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.jsp;

import javax.servlet.jsp.JspException;

public class SkipPageException
extends JspException {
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

