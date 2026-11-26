/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.http;

import jakarta.servlet.http.HttpSession;
import java.util.Enumeration;

@Deprecated
public interface HttpSessionContext {
    @Deprecated
    public HttpSession getSession(String var1);

    @Deprecated
    public Enumeration<String> getIds();
}

