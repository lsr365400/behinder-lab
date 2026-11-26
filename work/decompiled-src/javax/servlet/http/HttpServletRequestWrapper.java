/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.http;

import java.security.Principal;
import java.util.Enumeration;
import javax.servlet.ServletRequestWrapper;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public class HttpServletRequestWrapper
extends ServletRequestWrapper
implements HttpServletRequest {
    public HttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    private HttpServletRequest _getHttpServletRequest() {
        return (HttpServletRequest)super.getRequest();
    }

    public String getAuthType() {
        return this._getHttpServletRequest().getAuthType();
    }

    public Cookie[] getCookies() {
        return this._getHttpServletRequest().getCookies();
    }

    public long getDateHeader(String name) {
        return this._getHttpServletRequest().getDateHeader(name);
    }

    public String getHeader(String name) {
        return this._getHttpServletRequest().getHeader(name);
    }

    public Enumeration getHeaders(String name) {
        return this._getHttpServletRequest().getHeaders(name);
    }

    public Enumeration getHeaderNames() {
        return this._getHttpServletRequest().getHeaderNames();
    }

    public int getIntHeader(String name) {
        return this._getHttpServletRequest().getIntHeader(name);
    }

    public String getMethod() {
        return this._getHttpServletRequest().getMethod();
    }

    public String getPathInfo() {
        return this._getHttpServletRequest().getPathInfo();
    }

    public String getPathTranslated() {
        return this._getHttpServletRequest().getPathTranslated();
    }

    public String getContextPath() {
        return this._getHttpServletRequest().getContextPath();
    }

    public String getQueryString() {
        return this._getHttpServletRequest().getQueryString();
    }

    public String getRemoteUser() {
        return this._getHttpServletRequest().getRemoteUser();
    }

    public boolean isUserInRole(String role) {
        return this._getHttpServletRequest().isUserInRole(role);
    }

    public Principal getUserPrincipal() {
        return this._getHttpServletRequest().getUserPrincipal();
    }

    public String getRequestedSessionId() {
        return this._getHttpServletRequest().getRequestedSessionId();
    }

    public String getRequestURI() {
        return this._getHttpServletRequest().getRequestURI();
    }

    public StringBuffer getRequestURL() {
        return this._getHttpServletRequest().getRequestURL();
    }

    public String getServletPath() {
        return this._getHttpServletRequest().getServletPath();
    }

    public HttpSession getSession(boolean create) {
        return this._getHttpServletRequest().getSession(create);
    }

    public HttpSession getSession() {
        return this._getHttpServletRequest().getSession();
    }

    public boolean isRequestedSessionIdValid() {
        return this._getHttpServletRequest().isRequestedSessionIdValid();
    }

    public boolean isRequestedSessionIdFromCookie() {
        return this._getHttpServletRequest().isRequestedSessionIdFromCookie();
    }

    public boolean isRequestedSessionIdFromURL() {
        return this._getHttpServletRequest().isRequestedSessionIdFromURL();
    }

    public boolean isRequestedSessionIdFromUrl() {
        return this._getHttpServletRequest().isRequestedSessionIdFromUrl();
    }
}

