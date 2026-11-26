/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp;

import jakarta.servlet.Servlet;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.jsp.JspApplicationContext;
import jakarta.servlet.jsp.JspEngineInfo;
import jakarta.servlet.jsp.PageContext;

public abstract class JspFactory {
    private static volatile JspFactory deflt = null;

    public static void setDefaultFactory(JspFactory deflt) {
        JspFactory.deflt = deflt;
    }

    public static JspFactory getDefaultFactory() {
        return deflt;
    }

    public abstract PageContext getPageContext(Servlet var1, ServletRequest var2, ServletResponse var3, String var4, boolean var5, int var6, boolean var7);

    public abstract void releasePageContext(PageContext var1);

    public abstract JspEngineInfo getEngineInfo();

    public abstract JspApplicationContext getJspApplicationContext(ServletContext var1);
}

