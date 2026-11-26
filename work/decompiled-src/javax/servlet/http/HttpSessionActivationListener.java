/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.http;

import java.util.EventListener;
import javax.servlet.http.HttpSessionEvent;

public interface HttpSessionActivationListener
extends EventListener {
    public void sessionWillPassivate(HttpSessionEvent var1);

    public void sessionDidActivate(HttpSessionEvent var1);
}

