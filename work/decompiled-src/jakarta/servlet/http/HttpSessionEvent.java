/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.http;

import jakarta.servlet.http.HttpSession;
import java.util.EventObject;

public class HttpSessionEvent
extends EventObject {
    private static final long serialVersionUID = -7622791603672342895L;

    public HttpSessionEvent(HttpSession source2) {
        super(source2);
    }

    public HttpSession getSession() {
        return (HttpSession)super.getSource();
    }
}

