/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp.tagext;

import jakarta.servlet.jsp.JspContext;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.JspFragment;
import jakarta.servlet.jsp.tagext.JspTag;
import java.io.IOException;

public interface SimpleTag
extends JspTag {
    public void doTag() throws JspException, IOException;

    public void setParent(JspTag var1);

    public JspTag getParent();

    public void setJspContext(JspContext var1);

    public void setJspBody(JspFragment var1);
}

