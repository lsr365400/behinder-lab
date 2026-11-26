/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.jsp;

import javax.servlet.Servlet;

public interface JspPage
extends Servlet {
    public void jspInit();

    public void jspDestroy();
}

