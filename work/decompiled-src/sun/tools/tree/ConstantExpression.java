/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.java.Type;
import sun.tools.tree.Expression;

class ConstantExpression
extends Expression {
    public ConstantExpression(int n, long l, Type type) {
        super(n, l, type);
    }

    @Override
    public boolean isConstant() {
        return true;
    }
}

