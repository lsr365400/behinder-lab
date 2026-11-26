/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.server;

import com.sun.tools.hat.internal.model.JavaHeapObject;
import com.sun.tools.hat.internal.server.QueryHandler;
import java.util.Enumeration;

public class FinalizerObjectsQuery
extends QueryHandler {
    @Override
    public void run() {
        Enumeration enumeration = this.snapshot.getFinalizerObjects();
        this.startHtml("Objects pending finalization");
        this.out.println("<a href='/finalizerSummary/'>Finalizer summary</a>");
        this.out.println("<h1>Objects pending finalization</h1>");
        while (enumeration.hasMoreElements()) {
            this.printThing((JavaHeapObject)enumeration.nextElement());
            this.out.println("<br>");
        }
        this.endHtml();
    }
}

