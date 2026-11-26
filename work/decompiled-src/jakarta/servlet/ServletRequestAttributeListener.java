/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet;

import jakarta.servlet.ServletRequestAttributeEvent;
import java.util.EventListener;

public interface ServletRequestAttributeListener
extends EventListener {
    default public void attributeAdded(ServletRequestAttributeEvent srae) {
    }

    default public void attributeRemoved(ServletRequestAttributeEvent srae) {
    }

    default public void attributeReplaced(ServletRequestAttributeEvent srae) {
    }
}

