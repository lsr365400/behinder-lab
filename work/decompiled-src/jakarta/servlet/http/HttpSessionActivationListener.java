/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.http;

import jakarta.servlet.http.HttpSessionEvent;
import java.util.EventListener;

public interface HttpSessionActivationListener
extends EventListener {
    default public void sessionWillPassivate(HttpSessionEvent se) {
    }

    default public void sessionDidActivate(HttpSessionEvent se) {
    }
}

