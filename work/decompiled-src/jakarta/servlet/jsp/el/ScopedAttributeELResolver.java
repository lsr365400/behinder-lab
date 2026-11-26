/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 * 
 * Could not load the following classes:
 *  jakarta.el.ELContext
 *  jakarta.el.ELResolver
 */
package jakarta.servlet.jsp.el;

import jakarta.el.ELContext;
import jakarta.el.ELResolver;
import jakarta.servlet.jsp.JspContext;
import jakarta.servlet.jsp.PageContext;
import java.beans.FeatureDescriptor;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Iterator;

public class ScopedAttributeELResolver
extends ELResolver {
    public Object getValue(ELContext context, Object base, Object property) {
        if (context == null) {
            throw new NullPointerException();
        }
        if (base == null && property instanceof String) {
            String attribute = (String)property;
            PageContext ctxt = (PageContext)context.getContext(JspContext.class);
            Object value = ctxt.findAttribute(attribute);
            if (value != null) {
                context.setPropertyResolved(true);
            }
            return value;
        }
        return null;
    }

    public Class<Object> getType(ELContext context, Object base, Object property) {
        if (context == null) {
            throw new NullPointerException();
        }
        if (base == null) {
            context.setPropertyResolved(true);
            return Object.class;
        }
        return null;
    }

    public void setValue(ELContext context, Object base, Object property, Object val) {
        if (context == null) {
            throw new NullPointerException();
        }
        if (base == null) {
            context.setPropertyResolved(true);
            if (property instanceof String) {
                String attr;
                PageContext ctxt = (PageContext)context.getContext(JspContext.class);
                if (ctxt.getAttribute(attr = (String)property, 2) != null) {
                    ctxt.setAttribute(attr, val, 2);
                } else if (ctxt.getAttribute(attr, 3) != null) {
                    ctxt.setAttribute(attr, val, 3);
                } else if (ctxt.getAttribute(attr, 4) != null) {
                    ctxt.setAttribute(attr, val, 4);
                } else {
                    ctxt.setAttribute(attr, val, 1);
                }
            }
        }
    }

    public boolean isReadOnly(ELContext context, Object base, Object property) {
        if (context == null) {
            throw new NullPointerException();
        }
        if (base == null) {
            context.setPropertyResolved(true);
        }
        return false;
    }

    @Deprecated(forRemoval=true, since="JSP 3.1")
    public Iterator<FeatureDescriptor> getFeatureDescriptors(ELContext context, Object base) {
        FeatureDescriptor descriptor;
        Object value;
        String name;
        ArrayList<FeatureDescriptor> list = new ArrayList<FeatureDescriptor>();
        PageContext ctxt = (PageContext)context.getContext(JspContext.class);
        Enumeration<String> attrs = ctxt.getAttributeNamesInScope(1);
        while (attrs.hasMoreElements()) {
            name = attrs.nextElement();
            value = ctxt.getAttribute(name, 1);
            descriptor = new FeatureDescriptor();
            descriptor.setName(name);
            descriptor.setDisplayName(name);
            descriptor.setShortDescription("page scope attribute");
            descriptor.setExpert(false);
            descriptor.setHidden(false);
            descriptor.setPreferred(true);
            descriptor.setValue("type", value.getClass());
            descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
            list.add(descriptor);
        }
        attrs = ctxt.getAttributeNamesInScope(2);
        while (attrs.hasMoreElements()) {
            name = attrs.nextElement();
            value = ctxt.getAttribute(name, 2);
            descriptor = new FeatureDescriptor();
            descriptor.setName(name);
            descriptor.setDisplayName(name);
            descriptor.setShortDescription("request scope attribute");
            descriptor.setExpert(false);
            descriptor.setHidden(false);
            descriptor.setPreferred(true);
            descriptor.setValue("type", value.getClass());
            descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
            list.add(descriptor);
        }
        attrs = ctxt.getAttributeNamesInScope(3);
        while (attrs.hasMoreElements()) {
            name = attrs.nextElement();
            value = ctxt.getAttribute(name, 3);
            descriptor = new FeatureDescriptor();
            descriptor.setName(name);
            descriptor.setDisplayName(name);
            descriptor.setShortDescription("session scope attribute");
            descriptor.setExpert(false);
            descriptor.setHidden(false);
            descriptor.setPreferred(true);
            descriptor.setValue("type", value.getClass());
            descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
            list.add(descriptor);
        }
        attrs = ctxt.getAttributeNamesInScope(4);
        while (attrs.hasMoreElements()) {
            name = attrs.nextElement();
            value = ctxt.getAttribute(name, 4);
            descriptor = new FeatureDescriptor();
            descriptor.setName(name);
            descriptor.setDisplayName(name);
            descriptor.setShortDescription("application scope attribute");
            descriptor.setExpert(false);
            descriptor.setHidden(false);
            descriptor.setPreferred(true);
            descriptor.setValue("type", value.getClass());
            descriptor.setValue("resolvableAtDesignTime", Boolean.TRUE);
            list.add(descriptor);
        }
        return list.iterator();
    }

    public Class<String> getCommonPropertyType(ELContext context, Object base) {
        if (base == null) {
            return String.class;
        }
        return null;
    }
}

