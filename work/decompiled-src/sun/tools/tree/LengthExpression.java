/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.UnaryExpression;
import sun.tools.tree.Vset;

public class LengthExpression
extends UnaryExpression {
    public LengthExpression(long l, Expression expression) {
        super(148, l, Type.tInt, expression);
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        vset = this.right.checkValue(environment, context, vset, hashtable);
        if (!this.right.type.isType(9)) {
            environment.error(this.where, "invalid.length", this.right.type);
        }
        return vset;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        this.right.codeValue(environment, context, assembler);
        assembler.add(this.where, 190);
    }
}

