/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.IncDecExpression;

public class PostDecExpression
extends IncDecExpression {
    public PostDecExpression(long l, Expression expression) {
        super(45, l, expression);
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        this.codeIncDec(environment, context, assembler, false, false, true);
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        this.codeIncDec(environment, context, assembler, false, false, false);
    }
}

