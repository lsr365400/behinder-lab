/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaClass;
import com.sun.tools.hat.internal.model.JavaField;
import com.sun.tools.hat.internal.model.JavaHeapObject;
import com.sun.tools.hat.internal.model.JavaObjectRef;
import com.sun.tools.hat.internal.model.JavaThing;
import com.sun.tools.hat.internal.model.Root;
import com.sun.tools.hat.internal.model.Snapshot;

public class JavaStatic {
    private JavaField field;
    private JavaThing value;

    public JavaStatic(JavaField javaField, JavaThing javaThing) {
        this.field = javaField;
        this.value = javaThing;
    }

    public void resolve(JavaClass javaClass, Snapshot snapshot) {
        long l = -1L;
        if (this.value instanceof JavaObjectRef) {
            l = ((JavaObjectRef)this.value).getId();
        }
        this.value = this.value.dereference(snapshot, this.field);
        if (this.value.isHeapAllocated() && javaClass.getLoader() == snapshot.getNullThing()) {
            JavaHeapObject javaHeapObject = (JavaHeapObject)this.value;
            String string = "Static reference from " + javaClass.getName() + "." + this.field.getName();
            snapshot.addRoot(new Root(l, javaClass.getId(), 9, string));
        }
    }

    public JavaField getField() {
        return this.field;
    }

    public JavaThing getValue() {
        return this.value;
    }
}

