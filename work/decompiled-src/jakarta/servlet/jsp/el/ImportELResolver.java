/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 * 
 * Could not load the following classes:
 *  jakarta.el.ELClass
 *  jakarta.el.ELContext
 *  jakarta.el.ELResolver
 */
package jakarta.servlet.jsp.el;

import jakarta.el.ELClass;
import jakarta.el.ELContext;
import jakarta.el.ELResolver;

public class ImportELResolver
extends ELResolver {
    public Object getValue(ELContext context, Object base, Object property) {
        if (context == null) {
            throw new NullPointerException();
        }
        if (base == null && property instanceof String && context.getImportHandler() != null) {
            String attribute = (String)property;
            ELClass value = null;
            Class c = context.getImportHandler().resolveClass(attribute);
            if (c != null) {
                value = new ELClass(c);
            }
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
        return null;
    }

    public void setValue(ELContext context, Object base, Object property, Object val) {
        if (context == null) {
            throw new NullPointerException();
        }
    }

    public boolean isReadOnly(ELContext context, Object base, Object property) {
        if (context == null) {
            throw new NullPointerException();
        }
        return false;
    }

    public Class<String> getCommonPropertyType(ELContext context, Object base) {
        return null;
    }
}

