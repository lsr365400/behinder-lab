/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet;

import java.util.EventObject;
import javax.servlet.ServletContext;

public class ServletContextEvent
extends EventObject {
    public ServletContextEvent(ServletContext source2) {
        super(source2);
    }

    public ServletContext getServletContext() {
        return (ServletContext)super.getSource();
    }
}

