/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.server;

import com.sun.tools.hat.internal.model.JavaHeapObject;
import com.sun.tools.hat.internal.model.Root;
import com.sun.tools.hat.internal.server.QueryHandler;
import com.sun.tools.hat.internal.util.ArraySorter;
import com.sun.tools.hat.internal.util.Comparer;

class AllRootsQuery
extends QueryHandler {
    @Override
    public void run() {
        this.startHtml("All Members of the Rootset");
        Object[] objectArray = this.snapshot.getRootsArray();
        ArraySorter.sort(objectArray, new Comparer(){

            @Override
            public int compare(Object object, Object object2) {
                Root root = (Root)object;
                Root root2 = (Root)object2;
                int n = root.getType() - root2.getType();
                if (n != 0) {
                    return -n;
                }
                return root.getDescription().compareTo(root2.getDescription());
            }
        });
        int n = 0;
        for (int i = 0; i < objectArray.length; ++i) {
            Object object = objectArray[i];
            if (((Root)object).getType() != n) {
                n = ((Root)object).getType();
                this.out.print("<h2>");
                this.print(((Root)object).getTypeName() + " References");
                this.out.println("</h2>");
            }
            this.printRoot((Root)object);
            if (((Root)object).getReferer() != null) {
                this.out.print("<small> (from ");
                this.printThingAnchorTag(((Root)object).getReferer().getId());
                this.print(((Root)object).getReferer().toString());
                this.out.print(")</a></small>");
            }
            this.out.print(" :<br>");
            JavaHeapObject javaHeapObject = this.snapshot.findThing(((Root)object).getId());
            if (javaHeapObject == null) continue;
            this.print("--> ");
            this.printThing(javaHeapObject);
            this.out.println("<br>");
        }
        this.out.println("<h2>Other Queries</h2>");
        this.out.println("<ul>");
        this.out.println("<li>");
        this.printAnchorStart();
        this.out.print("\">");
        this.print("Show All Classes");
        this.out.println("</a>");
        this.out.println("</ul>");
        this.endHtml();
    }
}

