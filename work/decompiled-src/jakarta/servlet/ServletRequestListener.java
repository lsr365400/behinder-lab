/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet;

import jakarta.servlet.ServletRequestEvent;
import java.util.EventListener;

public interface ServletRequestListener
extends EventListener {
    default public void requestDestroyed(ServletRequestEvent sre) {
    }

    default public void requestInitialized(ServletRequestEvent sre) {
    }
}

