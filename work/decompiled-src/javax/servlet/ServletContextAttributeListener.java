/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet;

import java.util.EventListener;
import javax.servlet.ServletContextAttributeEvent;

public interface ServletContextAttributeListener
extends EventListener {
    public void attributeAdded(ServletContextAttributeEvent var1);

    public void attributeRemoved(ServletContextAttributeEvent var1);

    public void attributeReplaced(ServletContextAttributeEvent var1);
}

