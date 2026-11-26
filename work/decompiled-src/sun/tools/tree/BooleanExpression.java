/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.asm.Label;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.ConditionVars;
import sun.tools.tree.ConstantExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Vset;

public class BooleanExpression
extends ConstantExpression {
    boolean value;

    public BooleanExpression(long l, boolean bl) {
        super(61, l, Type.tBoolean);
        this.value = bl;
    }

    @Override
    public Object getValue() {
        return new Integer(this.value ? 1 : 0);
    }

    @Override
    public boolean equals(boolean bl) {
        return this.value == bl;
    }

    @Override
    public boolean equalsDefault() {
        return !this.value;
    }

    @Override
    public void checkCondition(Environment environment, Context context, Vset vset, Hashtable hashtable, ConditionVars conditionVars) {
        if (this.value) {
            conditionVars.vsFalse = Vset.DEAD_END;
            conditionVars.vsTrue = vset;
        } else {
            conditionVars.vsFalse = vset;
            conditionVars.vsTrue = Vset.DEAD_END;
        }
    }

    @Override
    void codeBranch(Environment environment, Context context, Assembler assembler, Label label, boolean bl) {
        if (this.value == bl) {
            assembler.add(this.where, 167, label);
        }
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        assembler.add(this.where, 18, new Integer(this.value ? 1 : 0));
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print(this.value ? "true" : "false");
    }
}

