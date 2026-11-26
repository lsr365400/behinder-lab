/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 * 
 * Could not load the following classes:
 *  jakarta.el.ELContext
 *  jakarta.el.ELResolver
 *  jakarta.el.PropertyNotFoundException
 */
package jakarta.servlet.jsp.el;

import jakarta.el.ELContext;
import jakarta.el.ELResolver;
import jakarta.el.PropertyNotFoundException;
import java.util.ResourceBundle;

public class NotFoundELResolver
extends ELResolver {
    private static final String LSTRING_FILE = "jakarta.servlet.jsp.LocalStrings";
    private static final ResourceBundle lStrings = ResourceBundle.getBundle("jakarta.servlet.jsp.LocalStrings");

    public Object getValue(ELContext context, Object base, Object property) {
        if (context == null) {
            throw new NullPointerException();
        }
        Object obj = context.getContext(((Object)((Object)this)).getClass());
        if (obj instanceof Boolean && ((Boolean)obj).booleanValue()) {
            throw new PropertyNotFoundException(lStrings.getString("el.unknown.identifier") + " [" + property.toString() + "]");
        }
        context.setPropertyResolved(true);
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

