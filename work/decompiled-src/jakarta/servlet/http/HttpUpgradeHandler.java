/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.http;

import jakarta.servlet.http.WebConnection;

public interface HttpUpgradeHandler {
    public void init(WebConnection var1);

    public void destroy();
}

