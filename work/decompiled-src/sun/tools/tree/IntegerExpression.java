/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.ConstantExpression;
import sun.tools.tree.Context;

public class IntegerExpression
extends ConstantExpression {
    int value;

    IntegerExpression(int n, long l, Type type, int n2) {
        super(n, l, type);
        this.value = n2;
    }

    @Override
    public boolean fitsType(Environment environment, Context context, Type type) {
        if (this.type.isType(2)) {
            return super.fitsType(environment, context, type);
        }
        switch (type.getTypeCode()) {
            case 1: {
                return this.value == (byte)this.value;
            }
            case 3: {
                return this.value == (short)this.value;
            }
            case 2: {
                return this.value == (char)this.value;
            }
        }
        return super.fitsType(environment, context, type);
    }

    @Override
    public Object getValue() {
        return new Integer(this.value);
    }

    @Override
    public boolean equals(int n) {
        return this.value == n;
    }

    @Override
    public boolean equalsDefault() {
        return this.value == 0;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        assembler.add(this.where, 18, new Integer(this.value));
    }
}

