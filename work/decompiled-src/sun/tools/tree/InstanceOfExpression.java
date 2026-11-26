/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.asm.Label;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.BinaryExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.TypeExpression;
import sun.tools.tree.Vset;

public class InstanceOfExpression
extends BinaryExpression {
    public InstanceOfExpression(long l, Expression expression, Expression expression2) {
        super(25, l, Type.tBoolean, expression, expression2);
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        vset = this.left.checkValue(environment, context, vset, hashtable);
        this.right = new TypeExpression(this.right.where, this.right.toType(environment, context));
        if (this.right.type.isType(13) || this.left.type.isType(13)) {
            return vset;
        }
        if (!this.right.type.inMask(1536)) {
            environment.error(this.right.where, "invalid.arg.type", this.right.type, opNames[this.op]);
            return vset;
        }
        try {
            if (!environment.explicitCast(this.left.type, this.right.type)) {
                environment.error(this.where, "invalid.instanceof", this.left.type, this.right.type);
            }
        } catch (ClassNotFound classNotFound) {
            environment.error(this.where, "class.not.found", classNotFound.name, opNames[this.op]);
        }
        return vset;
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        return this.left.inline(environment, context);
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        this.left = this.left.inlineValue(environment, context);
        return this;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        if (context == null) {
            return 1 + this.left.costInline(n, environment, context);
        }
        ClassDefinition classDefinition = context.field.getClassDefinition();
        try {
            if (this.right.type.isType(9) || classDefinition.permitInlinedAccess(environment, environment.getClassDeclaration(this.right.type))) {
                return 1 + this.left.costInline(n, environment, context);
            }
        } catch (ClassNotFound classNotFound) {
            // empty catch block
        }
        return n;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        this.left.codeValue(environment, context, assembler);
        if (this.right.type.isType(10)) {
            assembler.add(this.where, 193, environment.getClassDeclaration(this.right.type));
        } else {
            assembler.add(this.where, 193, this.right.type);
        }
    }

    @Override
    void codeBranch(Environment environment, Context context, Assembler assembler, Label label, boolean bl) {
        this.codeValue(environment, context, assembler);
        assembler.add(this.where, bl ? 154 : 153, label, bl);
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        this.left.code(environment, context, assembler);
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print("(" + opNames[this.op] + " ");
        this.left.print(printStream);
        printStream.print(" ");
        if (this.right.op == 147) {
            printStream.print(this.right.type.toString());
        } else {
            this.right.print(printStream);
        }
        printStream.print(")");
    }
}

