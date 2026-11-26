/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.tools.internal.xjc.reader.xmlschema.ClassSelector;
import com.sun.tools.internal.xjc.reader.xmlschema.ErrorReporter;

public abstract class BindingComponent {
    protected BindingComponent() {
        Ring.add(this);
    }

    protected final ErrorReporter getErrorReporter() {
        return Ring.get(ErrorReporter.class);
    }

    protected final ClassSelector getClassSelector() {
        return Ring.get(ClassSelector.class);
    }
}

