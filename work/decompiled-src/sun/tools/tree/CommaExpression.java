/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.BinaryExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.Vset;

public class CommaExpression
extends BinaryExpression {
    public CommaExpression(long l, Expression expression, Expression expression2) {
        super(0, l, expression2 != null ? expression2.type : Type.tVoid, expression, expression2);
    }

    @Override
    public Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        vset = this.left.check(environment, context, vset, hashtable);
        vset = this.right.check(environment, context, vset, hashtable);
        return vset;
    }

    @Override
    void selectType(Environment environment, Context context, int n) {
        this.type = this.right.type;
    }

    @Override
    Expression simplify() {
        if (this.left == null) {
            return this.right;
        }
        if (this.right == null) {
            return this.left;
        }
        return this;
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        if (this.left != null) {
            this.left = this.left.inline(environment, context);
        }
        if (this.right != null) {
            this.right = this.right.inline(environment, context);
        }
        return this.simplify();
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        if (this.left != null) {
            this.left = this.left.inline(environment, context);
        }
        if (this.right != null) {
            this.right = this.right.inlineValue(environment, context);
        }
        return this.simplify();
    }

    @Override
    int codeLValue(Environment environment, Context context, Assembler assembler) {
        if (this.right == null) {
            return super.codeLValue(environment, context, assembler);
        }
        if (this.left != null) {
            this.left.code(environment, context, assembler);
        }
        return this.right.codeLValue(environment, context, assembler);
    }

    @Override
    void codeLoad(Environment environment, Context context, Assembler assembler) {
        if (this.right == null) {
            super.codeLoad(environment, context, assembler);
        } else {
            this.right.codeLoad(environment, context, assembler);
        }
    }

    @Override
    void codeStore(Environment environment, Context context, Assembler assembler) {
        if (this.right == null) {
            super.codeStore(environment, context, assembler);
        } else {
            this.right.codeStore(environment, context, assembler);
        }
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        if (this.left != null) {
            this.left.code(environment, context, assembler);
        }
        this.right.codeValue(environment, context, assembler);
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        if (this.left != null) {
            this.left.code(environment, context, assembler);
        }
        if (this.right != null) {
            this.right.code(environment, context, assembler);
        }
    }
}

