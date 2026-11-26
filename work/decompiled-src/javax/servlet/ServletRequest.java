/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Map;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletInputStream;

public interface ServletRequest {
    public Object getAttribute(String var1);

    public Enumeration getAttributeNames();

    public String getCharacterEncoding();

    public void setCharacterEncoding(String var1) throws UnsupportedEncodingException;

    public int getContentLength();

    public String getContentType();

    public ServletInputStream getInputStream() throws IOException;

    public String getParameter(String var1);

    public Enumeration getParameterNames();

    public String[] getParameterValues(String var1);

    public Map getParameterMap();

    public String getProtocol();

    public String getScheme();

    public String getServerName();

    public int getServerPort();

    public BufferedReader getReader() throws IOException;

    public String getRemoteAddr();

    public String getRemoteHost();

    public void setAttribute(String var1, Object var2);

    public void removeAttribute(String var1);

    public Locale getLocale();

    public Enumeration getLocales();

    public boolean isSecure();

    public RequestDispatcher getRequestDispatcher(String var1);

    public String getRealPath(String var1);

    public int getRemotePort();

    public String getLocalName();

    public String getLocalAddr();

    public int getLocalPort();
}

