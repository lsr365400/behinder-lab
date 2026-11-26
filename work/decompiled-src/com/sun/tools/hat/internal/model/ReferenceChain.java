/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaHeapObject;

public class ReferenceChain {
    JavaHeapObject obj;
    ReferenceChain next;

    public ReferenceChain(JavaHeapObject javaHeapObject, ReferenceChain referenceChain) {
        this.obj = javaHeapObject;
        this.next = referenceChain;
    }

    public JavaHeapObject getObj() {
        return this.obj;
    }

    public ReferenceChain getNext() {
        return this.next;
    }

    public int getDepth() {
        int n = 1;
        ReferenceChain referenceChain = this.next;
        while (referenceChain != null) {
            ++n;
            referenceChain = referenceChain.next;
        }
        return n;
    }
}

