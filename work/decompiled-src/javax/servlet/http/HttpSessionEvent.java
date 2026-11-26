/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.http;

import java.util.EventObject;
import javax.servlet.http.HttpSession;

public class HttpSessionEvent
extends EventObject {
    public HttpSessionEvent(HttpSession source2) {
        super(source2);
    }

    public HttpSession getSession() {
        return (HttpSession)super.getSource();
    }
}

