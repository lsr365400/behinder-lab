/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.BinaryExpression;
import sun.tools.tree.Context;
import sun.tools.tree.ConvertExpression;
import sun.tools.tree.Expression;
import sun.tools.tree.Vset;

public class CastExpression
extends BinaryExpression {
    public CastExpression(long l, Expression expression, Expression expression2) {
        super(34, l, expression.type, expression, expression2);
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        this.type = this.left.toType(environment, context);
        vset = this.right.checkValue(environment, context, vset, hashtable);
        if (this.type.isType(13) || this.right.type.isType(13)) {
            return vset;
        }
        if (this.type.equals(this.right.type)) {
            return vset;
        }
        try {
            if (environment.explicitCast(this.right.type, this.type)) {
                this.right = new ConvertExpression(this.where, this.type, this.right);
                return vset;
            }
        } catch (ClassNotFound classNotFound) {
            environment.error(this.where, "class.not.found", classNotFound.name, opNames[this.op]);
        }
        environment.error(this.where, "invalid.cast", this.right.type, this.type);
        return vset;
    }

    @Override
    public boolean isConstant() {
        if (this.type.inMask(1792) && !this.type.equals(Type.tString)) {
            return false;
        }
        return this.right.isConstant();
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        return this.right.inline(environment, context);
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        return this.right.inlineValue(environment, context);
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        if (context == null) {
            return 1 + this.right.costInline(n, environment, context);
        }
        ClassDefinition classDefinition = context.field.getClassDefinition();
        try {
            if (this.left.type.isType(9) || classDefinition.permitInlinedAccess(environment, environment.getClassDeclaration(this.left.type))) {
                return 1 + this.right.costInline(n, environment, context);
            }
        } catch (ClassNotFound classNotFound) {
            // empty catch block
        }
        return n;
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print("(" + opNames[this.op] + " ");
        if (this.type.isType(13)) {
            this.left.print(printStream);
        } else {
            printStream.print(this.type);
        }
        printStream.print(" ");
        this.right.print(printStream);
        printStream.print(")");
    }
}

