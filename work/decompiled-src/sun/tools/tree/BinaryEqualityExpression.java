/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.java.ClassNotFound;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.BinaryExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;

public class BinaryEqualityExpression
extends BinaryExpression {
    public BinaryEqualityExpression(int n, long l, Expression expression, Expression expression2) {
        super(n, l, Type.tBoolean, expression, expression2);
    }

    @Override
    void selectType(Environment environment, Context context, int n) {
        if ((n & 0x2000) != 0) {
            return;
        }
        if ((n & 0x700) != 0) {
            try {
                if (environment.explicitCast(this.left.type, this.right.type) || environment.explicitCast(this.right.type, this.left.type)) {
                    return;
                }
                environment.error(this.where, "incompatible.type", this.left.type, this.left.type, this.right.type);
            } catch (ClassNotFound classNotFound) {
                environment.error(this.where, "class.not.found", classNotFound.name, opNames[this.op]);
            }
            return;
        }
        Type type = (n & 0x80) != 0 ? Type.tDouble : ((n & 0x40) != 0 ? Type.tFloat : ((n & 0x20) != 0 ? Type.tLong : ((n & 1) != 0 ? Type.tBoolean : Type.tInt)));
        this.left = this.convert(environment, context, type, this.left);
        this.right = this.convert(environment, context, type, this.right);
    }
}

