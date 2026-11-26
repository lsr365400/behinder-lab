/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.jsp;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.jsp.JspPage;

public interface HttpJspPage
extends JspPage {
    public void _jspService(HttpServletRequest var1, HttpServletResponse var2) throws ServletException, IOException;
}

