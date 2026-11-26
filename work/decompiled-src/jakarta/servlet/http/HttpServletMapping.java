/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.http;

import jakarta.servlet.http.MappingMatch;

public interface HttpServletMapping {
    public String getMatchValue();

    public String getPattern();

    public String getServletName();

    public MappingMatch getMappingMatch();
}

