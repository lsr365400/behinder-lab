/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp;

import jakarta.servlet.Servlet;

public interface JspPage
extends Servlet {
    public void jspInit();

    public void jspDestroy();
}

