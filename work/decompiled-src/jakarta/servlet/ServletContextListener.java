/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet;

import jakarta.servlet.ServletContextEvent;
import java.util.EventListener;

public interface ServletContextListener
extends EventListener {
    default public void contextInitialized(ServletContextEvent sce) {
    }

    default public void contextDestroyed(ServletContextEvent sce) {
    }
}

