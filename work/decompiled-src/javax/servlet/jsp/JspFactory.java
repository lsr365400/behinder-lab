/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.jsp;

import javax.servlet.Servlet;
import javax.servlet.ServletContext;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.jsp.JspApplicationContext;
import javax.servlet.jsp.JspEngineInfo;
import javax.servlet.jsp.PageContext;

public abstract class JspFactory {
    private static JspFactory deflt = null;

    public static synchronized void setDefaultFactory(JspFactory deflt) {
        JspFactory.deflt = deflt;
    }

    public static synchronized JspFactory getDefaultFactory() {
        if (deflt == null) {
            try {
                Class<?> factory2 = Class.forName("org.apache.jasper.runtime.JspFactoryImpl");
                if (factory2 != null) {
                    deflt = (JspFactory)factory2.newInstance();
                }
            } catch (Exception exception) {
                // empty catch block
            }
        }
        return deflt;
    }

    public abstract PageContext getPageContext(Servlet var1, ServletRequest var2, ServletResponse var3, String var4, boolean var5, int var6, boolean var7);

    public abstract void releasePageContext(PageContext var1);

    public abstract JspEngineInfo getEngineInfo();

    public abstract JspApplicationContext getJspApplicationContext(ServletContext var1);
}

