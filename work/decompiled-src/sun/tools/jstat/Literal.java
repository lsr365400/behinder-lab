/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.jstat;

import sun.tools.jstat.Expression;

public class Literal
extends Expression {
    private Object value;

    public Literal(Object object) {
        this.value = object;
    }

    public Object getValue() {
        return this.value;
    }

    public void setValue(Object object) {
        this.value = object;
    }

    @Override
    public String toString() {
        return this.value.toString();
    }
}

