/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.tree.AssignOpExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;

public class AssignShiftRightExpression
extends AssignOpExpression {
    public AssignShiftRightExpression(long l, Expression expression, Expression expression2) {
        super(8, l, expression, expression2);
    }

    @Override
    void codeOperation(Environment environment, Context context, Assembler assembler) {
        assembler.add(this.where, 122 + this.itype.getTypeCodeOffset());
    }
}

