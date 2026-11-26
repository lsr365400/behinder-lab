/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.server;

import com.sun.tools.hat.internal.model.JavaHeapObject;
import com.sun.tools.hat.internal.model.JavaThing;
import com.sun.tools.hat.internal.model.ReachableObjects;
import com.sun.tools.hat.internal.server.QueryHandler;

class ReachableQuery
extends QueryHandler {
    @Override
    public void run() {
        this.startHtml("Objects Reachable From " + this.query);
        long l = this.parseHex(this.query);
        JavaHeapObject javaHeapObject = this.snapshot.findThing(l);
        ReachableObjects reachableObjects = new ReachableObjects(javaHeapObject, this.snapshot.getReachableExcludes());
        long l2 = reachableObjects.getTotalSize();
        JavaThing[] javaThingArray = reachableObjects.getReachables();
        long l3 = javaThingArray.length;
        this.out.print("<strong>");
        this.printThing(javaHeapObject);
        this.out.println("</strong><br>");
        this.out.println("<br>");
        for (int i = 0; i < javaThingArray.length; ++i) {
            this.printThing(javaThingArray[i]);
            this.out.println("<br>");
        }
        this.printFields(reachableObjects.getUsedFields(), "Data Members Followed");
        this.printFields(reachableObjects.getExcludedFields(), "Excluded Data Members");
        this.out.println("<h2>Total of " + l3 + " instances occupying " + l2 + " bytes.</h2>");
        this.endHtml();
    }

    private void printFields(String[] stringArray, String string) {
        if (stringArray.length == 0) {
            return;
        }
        this.out.print("<h3>");
        this.print(string);
        this.out.println("</h3>");
        for (int i = 0; i < stringArray.length; ++i) {
            this.print(stringArray[i]);
            this.out.println("<br>");
        }
    }
}

