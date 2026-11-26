/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;

public class ServletContextAttributeEvent
extends ServletContextEvent {
    private String name;
    private Object value;

    public ServletContextAttributeEvent(ServletContext source2, String name, Object value) {
        super(source2);
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return this.name;
    }

    public Object getValue() {
        return this.value;
    }
}

