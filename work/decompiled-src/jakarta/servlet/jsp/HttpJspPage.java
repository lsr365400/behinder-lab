/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet.jsp;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.jsp.JspPage;
import java.io.IOException;

public interface HttpJspPage
extends JspPage {
    public void _jspService(HttpServletRequest var1, HttpServletResponse var2) throws ServletException, IOException;
}

