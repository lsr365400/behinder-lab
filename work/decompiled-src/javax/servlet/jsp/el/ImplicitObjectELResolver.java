/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 * 
 * Could not load the following classes:
 *  javax.el.ELContext
 *  javax.el.ELResolver
 *  javax.el.PropertyNotWritableException
 */
package javax.servlet.jsp.el;

import java.beans.FeatureDescriptor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import javax.el.ELContext;
import javax.el.ELResolver;
import javax.el.PropertyNotWritableException;
import javax.servlet.ServletContext;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.jsp.JspContext;
import javax.servlet.jsp.PageContext;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class ImplicitObjectELResolver
extends ELResolver {
    public Object getValue(ELContext context, Object base, Object property) {
        if (context == null) {
            throw new NullPointerException();
        }
        if (base != null) {
            return null;
        }
        PageContext ctxt = (PageContext)context.getContext(JspContext.class);
        if ("pageContext".equals(property)) {
            context.setPropertyResolved(true);
            return ctxt;
        }
        ImplicitObjects implicitObjects = ImplicitObjects.getImplicitObjects(ctxt);
        if ("pageScope".equals(property)) {
            context.setPropertyResolved(true);
            return implicitObjects.getPageScopeMap();
        }
        if ("requestScope".equals(property)) {
            context.setPropertyResolved(true);
            return implicitObjects.getRequestScopeMap();
        }
        if ("sessionScope".equals(property)) {
            context.setPropertyResolved(true);
            return implicitObjects.getSessionScopeMap();
        }
        if ("applicationScope".equals(property)) {
            context.setPropertyResolved(true);
            return implicitObjects.getApplicationScopeMap();
        }
        if ("param".equals(property)) {
            context.setPropertyResolved(true);
            return implicitObjects.getParamMap();
        }
        if ("paramValues".equals(property)) {
            context.setPropertyResolved(true);
            return implicitObjects.getParamsMap();
        }
        if ("header".equals(property)) {
            context.setPropertyResolved(true);
            return implicitObjects.getHeaderMap();
        }
        if ("headerValues".equals(property)) {
            context.setPropertyResolved(true);
            return implicitObjects.getHeadersMap();
        }
        if ("initParam".equals(property)) {
            context.setPropertyResolved(true);
            return implicitObjects.getInitParamMap();
        }
        if ("cookie".equals(property)) {
            context.setPropertyResolved(true);
            return implicitObjects.getCookieMap();
        }
        return null;
    }

    public Class getType(ELContext context, Object base, Object property) {
        if (context == null) {
            throw new NullPointerException();
        }
        if (base == null && ("pageContext".equals(property) || "pageScope".equals(property)) || "requestScope".equals(property) || "sessionScope".equals(property) || "applicationScope".equals(property) || "param".equals(property) || "paramValues".equals(property) || "header".equals(property) || "headerValues".equals(property) || "initParam".equals(property) || "cookie".equals(property)) {
            context.setPropertyResolved(true);
        }
        return null;
    }

    public void setValue(ELContext context, Object base, Object property, Object val) {
        if (context == null) {
            throw new NullPointerException();
        }
        if (base == null && ("pageContext".equals(property) || "pageScope".equals(property)) || "requestScope".equals(property) || "sessionScope".equals(property) || "applicationScope".equals(property) || "param".equals(property) || "paramValues".equals(property) || "header".equals(property) || "headerValues".equals(property) || "initParam".equals(property) || "cookie".equals(property)) {
            throw new PropertyNotWritableException();
        }
    }

    public boolean isReadOnly(ELContext context, Object base, Object property) {
        if (context == null) {
            throw new NullPointerException();
        }
        if (base == null && ("pageContext".equals(property) || "pageScope".equals(property)) || "requestScope".equals(property) || "sessionScope".equals(property) || "applicationScope".equals(property) || "param".equals(property) || "paramValues".equals(property) || "header".equals(property) || "headerValues".equals(property) || "initParam".equals(property) || "cookie".equals(property)) {
            context.setPropertyResolved(true);
            return true;
        }
        return false;
    }

    public Iterator<FeatureDescriptor> getFeatureDescriptors(ELContext context, Object base) {
        ArrayList<FeatureDescriptor> list = new ArrayList<FeatureDescriptor>(11);
        FeatureDescriptor descriptor = new FeatureDescriptor();
        descriptor.setName("pageContext");
        descriptor.setDisplayName("pageContext");
        descriptor.setExpert(false);
        descriptor.setHidden(false);
        descriptor.setPreferred(true);
        descriptor.setValue("type", PageContext.class);
        descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
        list.add(descriptor);
        descriptor = new FeatureDescriptor();
        descriptor.setName("pageScope");
        descriptor.setDisplayName("pageScope");
        descriptor.setExpert(false);
        descriptor.setHidden(false);
        descriptor.setPreferred(true);
        descriptor.setValue("type", Map.class);
        descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
        list.add(descriptor);
        descriptor = new FeatureDescriptor();
        descriptor.setName("requestScope");
        descriptor.setDisplayName("requestScope");
        descriptor.setExpert(false);
        descriptor.setHidden(false);
        descriptor.setPreferred(true);
        descriptor.setValue("type", Map.class);
        descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
        list.add(descriptor);
        descriptor = new FeatureDescriptor();
        descriptor.setName("sessionScope");
        descriptor.setDisplayName("sessionScope");
        descriptor.setExpert(false);
        descriptor.setHidden(false);
        descriptor.setPreferred(true);
        descriptor.setValue("type", Map.class);
        descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
        list.add(descriptor);
        descriptor = new FeatureDescriptor();
        descriptor.setName("applicationScope");
        descriptor.setDisplayName("applicationScope");
        descriptor.setExpert(false);
        descriptor.setHidden(false);
        descriptor.setPreferred(true);
        descriptor.setValue("type", Map.class);
        descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
        list.add(descriptor);
        descriptor = new FeatureDescriptor();
        descriptor.setName("param");
        descriptor.setDisplayName("param");
        descriptor.setExpert(false);
        descriptor.setHidden(false);
        descriptor.setPreferred(true);
        descriptor.setValue("type", Map.class);
        descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
        list.add(descriptor);
        descriptor = new FeatureDescriptor();
        descriptor.setName("paramValues");
        descriptor.setDisplayName("paramValues");
        descriptor.setExpert(false);
        descriptor.setHidden(false);
        descriptor.setPreferred(true);
        descriptor.setValue("type", Map.class);
        descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
        list.add(descriptor);
        descriptor = new FeatureDescriptor();
        descriptor.setName("header");
        descriptor.setDisplayName("header");
        descriptor.setExpert(false);
        descriptor.setHidden(false);
        descriptor.setPreferred(true);
        descriptor.setValue("type", Map.class);
        descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
        list.add(descriptor);
        descriptor = new FeatureDescriptor();
        descriptor.setName("headerValues");
        descriptor.setDisplayName("headerValues");
        descriptor.setExpert(false);
        descriptor.setHidden(false);
        descriptor.setPreferred(true);
        descriptor.setValue("type", Map.class);
        descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
        list.add(descriptor);
        descriptor = new FeatureDescriptor();
        descriptor.setName("cookie");
        descriptor.setDisplayName("cookie");
        descriptor.setExpert(false);
        descriptor.setHidden(false);
        descriptor.setPreferred(true);
        descriptor.setValue("type", Map.class);
        descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
        list.add(descriptor);
        descriptor = new FeatureDescriptor();
        descriptor.setName("initParam");
        descriptor.setDisplayName("initParam");
        descriptor.setExpert(false);
        descriptor.setHidden(false);
        descriptor.setPreferred(true);
        descriptor.setValue("type", Map.class);
        descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
        list.add(descriptor);
        return list.iterator();
    }

    public Class<String> getCommonPropertyType(ELContext context, Object base) {
        if (base == null) {
            return String.class;
        }
        return null;
    }

    private static abstract class EnumeratedMap
    implements Map {
        Map mMap;

        private EnumeratedMap() {
        }

        public void clear() {
            throw new UnsupportedOperationException();
        }

        public boolean containsKey(Object pKey) {
            return this.getValue(pKey) != null;
        }

        public boolean containsValue(Object pValue) {
            return this.getAsMap().containsValue(pValue);
        }

        public Set entrySet() {
            return this.getAsMap().entrySet();
        }

        public Object get(Object pKey) {
            return this.getValue(pKey);
        }

        public boolean isEmpty() {
            return !this.enumerateKeys().hasMoreElements();
        }

        public Set keySet() {
            return this.getAsMap().keySet();
        }

        public Object put(Object pKey, Object pValue) {
            throw new UnsupportedOperationException();
        }

        public void putAll(Map pMap) {
            throw new UnsupportedOperationException();
        }

        public Object remove(Object pKey) {
            throw new UnsupportedOperationException();
        }

        public int size() {
            return this.getAsMap().size();
        }

        public Collection values() {
            return this.getAsMap().values();
        }

        public abstract Enumeration enumerateKeys();

        public abstract boolean isMutable();

        public abstract Object getValue(Object var1);

        public Map getAsMap() {
            if (this.mMap != null) {
                return this.mMap;
            }
            Map m = this.convertToMap();
            if (!this.isMutable()) {
                this.mMap = m;
            }
            return m;
        }

        Map convertToMap() {
            HashMap ret = new HashMap();
            Enumeration e = this.enumerateKeys();
            while (e.hasMoreElements()) {
                Object key = e.nextElement();
                Object value = this.getValue(key);
                ret.put(key, value);
            }
            return ret;
        }
    }

    private static class ImplicitObjects {
        static final String sAttributeName = "org.apache.taglibs.standard.ImplicitObjects";
        PageContext mContext;
        Map mPage;
        Map mRequest;
        Map mSession;
        Map mApplication;
        Map mParam;
        Map mParams;
        Map mHeader;
        Map mHeaders;
        Map mInitParam;
        Map mCookie;

        public ImplicitObjects(PageContext pContext) {
            this.mContext = pContext;
        }

        public static ImplicitObjects getImplicitObjects(PageContext pContext) {
            ImplicitObjects objs = (ImplicitObjects)pContext.getAttribute(sAttributeName, 1);
            if (objs == null) {
                objs = new ImplicitObjects(pContext);
                pContext.setAttribute(sAttributeName, objs, 1);
            }
            return objs;
        }

        public Map getPageScopeMap() {
            if (this.mPage == null) {
                this.mPage = ImplicitObjects.createPageScopeMap(this.mContext);
            }
            return this.mPage;
        }

        public Map getRequestScopeMap() {
            if (this.mRequest == null) {
                this.mRequest = ImplicitObjects.createRequestScopeMap(this.mContext);
            }
            return this.mRequest;
        }

        public Map getSessionScopeMap() {
            if (this.mSession == null) {
                this.mSession = ImplicitObjects.createSessionScopeMap(this.mContext);
            }
            return this.mSession;
        }

        public Map getApplicationScopeMap() {
            if (this.mApplication == null) {
                this.mApplication = ImplicitObjects.createApplicationScopeMap(this.mContext);
            }
            return this.mApplication;
        }

        public Map getParamMap() {
            if (this.mParam == null) {
                this.mParam = ImplicitObjects.createParamMap(this.mContext);
            }
            return this.mParam;
        }

        public Map getParamsMap() {
            if (this.mParams == null) {
                this.mParams = ImplicitObjects.createParamsMap(this.mContext);
            }
            return this.mParams;
        }

        public Map getHeaderMap() {
            if (this.mHeader == null) {
                this.mHeader = ImplicitObjects.createHeaderMap(this.mContext);
            }
            return this.mHeader;
        }

        public Map getHeadersMap() {
            if (this.mHeaders == null) {
                this.mHeaders = ImplicitObjects.createHeadersMap(this.mContext);
            }
            return this.mHeaders;
        }

        public Map getInitParamMap() {
            if (this.mInitParam == null) {
                this.mInitParam = ImplicitObjects.createInitParamMap(this.mContext);
            }
            return this.mInitParam;
        }

        public Map getCookieMap() {
            if (this.mCookie == null) {
                this.mCookie = ImplicitObjects.createCookieMap(this.mContext);
            }
            return this.mCookie;
        }

        public static Map createPageScopeMap(PageContext pContext) {
            final PageContext context = pContext;
            return new EnumeratedMap(){

                public Enumeration enumerateKeys() {
                    return context.getAttributeNamesInScope(1);
                }

                public Object getValue(Object pKey) {
                    if (pKey instanceof String) {
                        return context.getAttribute((String)pKey, 1);
                    }
                    return null;
                }

                public boolean isMutable() {
                    return true;
                }
            };
        }

        public static Map createRequestScopeMap(PageContext pContext) {
            final PageContext context = pContext;
            return new EnumeratedMap(){

                public Enumeration enumerateKeys() {
                    return context.getAttributeNamesInScope(2);
                }

                public Object getValue(Object pKey) {
                    if (pKey instanceof String) {
                        return context.getAttribute((String)pKey, 2);
                    }
                    return null;
                }

                public boolean isMutable() {
                    return true;
                }
            };
        }

        public static Map createSessionScopeMap(PageContext pContext) {
            final PageContext context = pContext;
            return new EnumeratedMap(){

                public Enumeration enumerateKeys() {
                    return context.getAttributeNamesInScope(3);
                }

                public Object getValue(Object pKey) {
                    if (pKey instanceof String) {
                        return context.getAttribute((String)pKey, 3);
                    }
                    return null;
                }

                public boolean isMutable() {
                    return true;
                }
            };
        }

        public static Map createApplicationScopeMap(PageContext pContext) {
            final PageContext context = pContext;
            return new EnumeratedMap(){

                public Enumeration enumerateKeys() {
                    return context.getAttributeNamesInScope(4);
                }

                public Object getValue(Object pKey) {
                    if (pKey instanceof String) {
                        return context.getAttribute((String)pKey, 4);
                    }
                    return null;
                }

                public boolean isMutable() {
                    return true;
                }
            };
        }

        public static Map createParamMap(PageContext pContext) {
            final HttpServletRequest request = (HttpServletRequest)pContext.getRequest();
            return new EnumeratedMap(){

                public Enumeration enumerateKeys() {
                    return request.getParameterNames();
                }

                public Object getValue(Object pKey) {
                    if (pKey instanceof String) {
                        return request.getParameter((String)pKey);
                    }
                    return null;
                }

                public boolean isMutable() {
                    return false;
                }
            };
        }

        public static Map createParamsMap(PageContext pContext) {
            final HttpServletRequest request = (HttpServletRequest)pContext.getRequest();
            return new EnumeratedMap(){

                public Enumeration enumerateKeys() {
                    return request.getParameterNames();
                }

                public Object getValue(Object pKey) {
                    if (pKey instanceof String) {
                        return request.getParameterValues((String)pKey);
                    }
                    return null;
                }

                public boolean isMutable() {
                    return false;
                }
            };
        }

        public static Map createHeaderMap(PageContext pContext) {
            final HttpServletRequest request = (HttpServletRequest)pContext.getRequest();
            return new EnumeratedMap(){

                public Enumeration enumerateKeys() {
                    return request.getHeaderNames();
                }

                public Object getValue(Object pKey) {
                    if (pKey instanceof String) {
                        return request.getHeader((String)pKey);
                    }
                    return null;
                }

                public boolean isMutable() {
                    return false;
                }
            };
        }

        public static Map createHeadersMap(PageContext pContext) {
            final HttpServletRequest request = (HttpServletRequest)pContext.getRequest();
            return new EnumeratedMap(){

                public Enumeration enumerateKeys() {
                    return request.getHeaderNames();
                }

                public Object getValue(Object pKey) {
                    if (pKey instanceof String) {
                        ArrayList l = new ArrayList();
                        Enumeration e = request.getHeaders((String)pKey);
                        if (e != null) {
                            while (e.hasMoreElements()) {
                                l.add(e.nextElement());
                            }
                        }
                        String[] ret = l.toArray(new String[l.size()]);
                        return ret;
                    }
                    return null;
                }

                public boolean isMutable() {
                    return false;
                }
            };
        }

        public static Map createInitParamMap(PageContext pContext) {
            final ServletContext context = pContext.getServletContext();
            return new EnumeratedMap(){

                public Enumeration enumerateKeys() {
                    return context.getInitParameterNames();
                }

                public Object getValue(Object pKey) {
                    if (pKey instanceof String) {
                        return context.getInitParameter((String)pKey);
                    }
                    return null;
                }

                public boolean isMutable() {
                    return false;
                }
            };
        }

        public static Map createCookieMap(PageContext pContext) {
            HttpServletRequest request = (HttpServletRequest)pContext.getRequest();
            Cookie[] cookies = request.getCookies();
            HashMap<String, Cookie> ret = new HashMap<String, Cookie>();
            for (int i = 0; cookies != null && i < cookies.length; ++i) {
                String name;
                Cookie cookie = cookies[i];
                if (cookie == null || ret.containsKey(name = cookie.getName())) continue;
                ret.put(name, cookie);
            }
            return ret;
        }
    }
}

