/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp.tagext;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.Tag;

public interface IterationTag
extends Tag {
    public static final int EVAL_BODY_AGAIN = 2;

    public int doAfterBody() throws JspException;
}

