/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp;

import jakarta.servlet.Servlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.jsp.ErrorData;
import jakarta.servlet.jsp.JspContext;
import jakarta.servlet.jsp.tagext.BodyContent;
import java.io.IOException;

public abstract class PageContext
extends JspContext {
    public static final int PAGE_SCOPE = 1;
    public static final int REQUEST_SCOPE = 2;
    public static final int SESSION_SCOPE = 3;
    public static final int APPLICATION_SCOPE = 4;
    public static final String PAGE = "jakarta.servlet.jsp.jspPage";
    public static final String PAGECONTEXT = "jakarta.servlet.jsp.jspPageContext";
    public static final String REQUEST = "jakarta.servlet.jsp.jspRequest";
    public static final String RESPONSE = "jakarta.servlet.jsp.jspResponse";
    public static final String CONFIG = "jakarta.servlet.jsp.jspConfig";
    public static final String SESSION = "jakarta.servlet.jsp.jspSession";
    public static final String OUT = "jakarta.servlet.jsp.jspOut";
    public static final String APPLICATION = "jakarta.servlet.jsp.jspApplication";
    public static final String EXCEPTION = "jakarta.servlet.jsp.jspException";

    public abstract void initialize(Servlet var1, ServletRequest var2, ServletResponse var3, String var4, boolean var5, int var6, boolean var7) throws IOException, IllegalStateException, IllegalArgumentException;

    public abstract void release();

    public abstract HttpSession getSession();

    public abstract Object getPage();

    public abstract ServletRequest getRequest();

    public abstract ServletResponse getResponse();

    public abstract Exception getException();

    public abstract ServletConfig getServletConfig();

    public abstract ServletContext getServletContext();

    public abstract void forward(String var1) throws ServletException, IOException;

    public abstract void include(String var1) throws ServletException, IOException;

    public abstract void include(String var1, boolean var2) throws ServletException, IOException;

    public abstract void handlePageException(Exception var1) throws ServletException, IOException;

    public abstract void handlePageException(Throwable var1) throws ServletException, IOException;

    public BodyContent pushBody() {
        return null;
    }

    public ErrorData getErrorData() {
        return new ErrorData((Throwable)this.getRequest().getAttribute("jakarta.servlet.error.exception"), (Integer)this.getRequest().getAttribute("jakarta.servlet.error.status_code"), (String)this.getRequest().getAttribute("jakarta.servlet.error.request_uri"), (String)this.getRequest().getAttribute("jakarta.servlet.error.servlet_name"));
    }
}

