/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.http;

import jakarta.servlet.http.HttpSessionEvent;
import java.util.EventListener;

public interface HttpSessionListener
extends EventListener {
    default public void sessionCreated(HttpSessionEvent se) {
    }

    default public void sessionDestroyed(HttpSessionEvent se) {
    }
}

