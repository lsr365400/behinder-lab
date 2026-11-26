/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.server;

import com.sun.tools.hat.internal.model.Root;
import com.sun.tools.hat.internal.model.StackTrace;
import com.sun.tools.hat.internal.server.QueryHandler;

class RootStackQuery
extends QueryHandler {
    @Override
    public void run() {
        int n = (int)this.parseHex(this.query);
        Root root = this.snapshot.getRootAt(n);
        if (root == null) {
            this.error("Root at " + n + " not found");
            return;
        }
        StackTrace stackTrace = root.getStackTrace();
        if (stackTrace == null || stackTrace.getFrames().length == 0) {
            this.error("No stack trace for " + root.getDescription());
            return;
        }
        this.startHtml("Stack Trace for " + root.getDescription());
        this.out.println("<p>");
        this.printStackTrace(stackTrace);
        this.out.println("</p>");
        this.endHtml();
    }
}

