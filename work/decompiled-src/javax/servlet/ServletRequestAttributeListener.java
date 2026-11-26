/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet;

import java.util.EventListener;
import javax.servlet.ServletRequestAttributeEvent;

public interface ServletRequestAttributeListener
extends EventListener {
    public void attributeAdded(ServletRequestAttributeEvent var1);

    public void attributeRemoved(ServletRequestAttributeEvent var1);

    public void attributeReplaced(ServletRequestAttributeEvent var1);
}

