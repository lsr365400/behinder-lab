/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 * 
 * Could not load the following classes:
 *  jakarta.el.ELContextListener
 *  jakarta.el.ELResolver
 *  jakarta.el.ExpressionFactory
 */
package jakarta.servlet.jsp;

import jakarta.el.ELContextListener;
import jakarta.el.ELResolver;
import jakarta.el.ExpressionFactory;

public interface JspApplicationContext {
    public void addELResolver(ELResolver var1);

    public ExpressionFactory getExpressionFactory();

    public void addELContextListener(ELContextListener var1);
}

