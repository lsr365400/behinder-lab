/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.jstat;

import sun.tools.jstat.Expression;

public class Identifier
extends Expression {
    private String name;
    private Object value;

    public Identifier(String string) {
        this.name = string;
    }

    public String getName() {
        return this.name;
    }

    public void setValue(Object object) {
        this.value = object;
    }

    public Object getValue() {
        return this.value;
    }

    public boolean isResolved() {
        return this.value != null;
    }

    @Override
    public String toString() {
        return this.name;
    }
}

