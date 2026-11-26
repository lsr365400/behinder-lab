/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 * 
 * Could not load the following classes:
 *  jakarta.el.ELContext
 */
package jakarta.servlet.jsp;

import jakarta.el.ELContext;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.el.ExpressionEvaluator;
import jakarta.servlet.jsp.el.VariableResolver;
import java.io.Writer;
import java.util.Enumeration;

public abstract class JspContext {
    public abstract void setAttribute(String var1, Object var2);

    public abstract void setAttribute(String var1, Object var2, int var3);

    public abstract Object getAttribute(String var1);

    public abstract Object getAttribute(String var1, int var2);

    public abstract Object findAttribute(String var1);

    public abstract void removeAttribute(String var1);

    public abstract void removeAttribute(String var1, int var2);

    public abstract int getAttributesScope(String var1);

    public abstract Enumeration<String> getAttributeNamesInScope(int var1);

    public abstract JspWriter getOut();

    @Deprecated
    public abstract ExpressionEvaluator getExpressionEvaluator();

    @Deprecated
    public abstract VariableResolver getVariableResolver();

    public abstract ELContext getELContext();

    public JspWriter pushBody(Writer writer) {
        return null;
    }

    public JspWriter popBody() {
        return null;
    }
}

