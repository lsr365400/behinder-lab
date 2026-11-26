/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet;

import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Enumeration;
import java.util.Set;
import javax.servlet.RequestDispatcher;
import javax.servlet.Servlet;
import javax.servlet.ServletException;

public interface ServletContext {
    public ServletContext getContext(String var1);

    public int getMajorVersion();

    public int getMinorVersion();

    public String getMimeType(String var1);

    public Set getResourcePaths(String var1);

    public URL getResource(String var1) throws MalformedURLException;

    public InputStream getResourceAsStream(String var1);

    public RequestDispatcher getRequestDispatcher(String var1);

    public RequestDispatcher getNamedDispatcher(String var1);

    public Servlet getServlet(String var1) throws ServletException;

    public Enumeration getServlets();

    public Enumeration getServletNames();

    public void log(String var1);

    public void log(Exception var1, String var2);

    public void log(String var1, Throwable var2);

    public String getRealPath(String var1);

    public String getServerInfo();

    public String getInitParameter(String var1);

    public Enumeration getInitParameterNames();

    public Object getAttribute(String var1);

    public Enumeration getAttributeNames();

    public void setAttribute(String var1, Object var2);

    public void removeAttribute(String var1);

    public String getServletContextName();
}

