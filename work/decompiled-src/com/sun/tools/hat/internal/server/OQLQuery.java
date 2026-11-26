/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.server;

import com.sun.tools.hat.internal.oql.OQLEngine;
import com.sun.tools.hat.internal.oql.OQLException;
import com.sun.tools.hat.internal.oql.ObjectVisitor;
import com.sun.tools.hat.internal.server.QueryHandler;

class OQLQuery
extends QueryHandler {
    private OQLEngine engine;

    public OQLQuery(OQLEngine oQLEngine) {
        this.engine = oQLEngine;
    }

    @Override
    public void run() {
        int n;
        this.startHtml("Object Query Language (OQL) query");
        String string = null;
        if (this.query != null && !this.query.equals("") && (n = this.query.indexOf("?query=")) != -1 && this.query.length() > 7) {
            string = this.query.substring(n + 7);
        }
        this.out.println("<p align='center'><table>");
        this.out.println("<tr><td><b>");
        this.out.println("<a href='/'>All Classes (excluding platform)</a>");
        this.out.println("</b></td>");
        this.out.println("<td><b><a href='/oqlhelp/'>OQL Help</a></b></td></tr>");
        this.out.println("</table></p>");
        this.out.println("<form action='/oql/' method='get'>");
        this.out.println("<p align='center'>");
        this.out.println("<textarea name='query' cols=80 rows=10>");
        if (string != null) {
            this.println(string);
        }
        this.out.println("</textarea>");
        this.out.println("</p>");
        this.out.println("<p align='center'>");
        this.out.println("<input type='submit' value='Execute'></input>");
        this.out.println("</p>");
        this.out.println("</form>");
        if (string != null) {
            this.executeQuery(string);
        }
        this.endHtml();
    }

    private void executeQuery(String string) {
        try {
            this.out.println("<table border='1'>");
            this.engine.executeQuery(string, new ObjectVisitor(){

                @Override
                public boolean visit(Object object) {
                    OQLQuery.this.out.println("<tr><td>");
                    try {
                        OQLQuery.this.out.println(OQLQuery.this.engine.toHtml(object));
                    } catch (Exception exception) {
                        OQLQuery.this.printException(exception);
                    }
                    OQLQuery.this.out.println("</td></tr>");
                    return false;
                }
            });
            this.out.println("</table>");
        } catch (OQLException oQLException) {
            this.printException(oQLException);
        }
    }
}

