/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.http;

import java.util.Enumeration;
import javax.servlet.http.HttpSession;

public interface HttpSessionContext {
    public HttpSession getSession(String var1);

    public Enumeration getIds();
}

