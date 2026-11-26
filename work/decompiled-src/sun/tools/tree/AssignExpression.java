/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.tree.BinaryAssignExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.FieldUpdater;
import sun.tools.tree.IdentifierExpression;
import sun.tools.tree.Vset;

public class AssignExpression
extends BinaryAssignExpression {
    private FieldUpdater updater = null;

    public AssignExpression(long l, Expression expression, Expression expression2) {
        super(1, l, expression, expression2);
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        if (this.left instanceof IdentifierExpression) {
            vset = this.right.checkValue(environment, context, vset, hashtable);
            vset = this.left.checkLHS(environment, context, vset, hashtable);
        } else {
            vset = this.left.checkLHS(environment, context, vset, hashtable);
            vset = this.right.checkValue(environment, context, vset, hashtable);
        }
        this.type = this.left.type;
        this.right = this.convert(environment, context, this.type, this.right);
        this.updater = this.left.getAssigner(environment, context);
        return vset;
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        if (this.implementation != null) {
            return this.implementation.inlineValue(environment, context);
        }
        this.left = this.left.inlineLHS(environment, context);
        this.right = this.right.inlineValue(environment, context);
        if (this.updater != null) {
            this.updater = this.updater.inline(environment, context);
        }
        return this;
    }

    @Override
    public Expression copyInline(Context context) {
        if (this.implementation != null) {
            return this.implementation.copyInline(context);
        }
        AssignExpression assignExpression = (AssignExpression)this.clone();
        assignExpression.left = this.left.copyInline(context);
        assignExpression.right = this.right.copyInline(context);
        if (this.updater != null) {
            assignExpression.updater = this.updater.copyInline(context);
        }
        return assignExpression;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return this.updater != null ? this.right.costInline(n, environment, context) + this.updater.costInline(n, environment, context, false) : this.right.costInline(n, environment, context) + this.left.costInline(n, environment, context) + 2;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        if (this.updater == null) {
            int n = this.left.codeLValue(environment, context, assembler);
            this.right.codeValue(environment, context, assembler);
            this.codeDup(environment, context, assembler, this.right.type.stackSize(), n);
            this.left.codeStore(environment, context, assembler);
        } else {
            this.updater.startAssign(environment, context, assembler);
            this.right.codeValue(environment, context, assembler);
            this.updater.finishAssign(environment, context, assembler, true);
        }
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        if (this.updater == null) {
            this.left.codeLValue(environment, context, assembler);
            this.right.codeValue(environment, context, assembler);
            this.left.codeStore(environment, context, assembler);
        } else {
            this.updater.startAssign(environment, context, assembler);
            this.right.codeValue(environment, context, assembler);
            this.updater.finishAssign(environment, context, assembler, false);
        }
    }
}

