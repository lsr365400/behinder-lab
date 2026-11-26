/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import sun.tools.asm.Assembler;
import sun.tools.java.CompilerError;
import sun.tools.java.Environment;
import sun.tools.java.MemberDefinition;
import sun.tools.java.Type;
import sun.tools.tree.CodeContext;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.InlineReturnStatement;
import sun.tools.tree.Statement;

public class InlineMethodExpression
extends Expression {
    MemberDefinition field;
    Statement body;

    InlineMethodExpression(long l, Type type, MemberDefinition memberDefinition, Statement statement) {
        super(150, l, type);
        this.field = memberDefinition;
        this.body = statement;
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        this.body = this.body.inline(environment, new Context(context, this));
        if (this.body == null) {
            return null;
        }
        if (this.body.op == 149) {
            Expression expression = ((InlineReturnStatement)this.body).expr;
            if (expression != null && this.type.isType(11)) {
                throw new CompilerError("value on inline-void return");
            }
            return expression;
        }
        return this;
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        return this.inline(environment, context);
    }

    @Override
    public Expression copyInline(Context context) {
        InlineMethodExpression inlineMethodExpression = (InlineMethodExpression)this.clone();
        if (this.body != null) {
            inlineMethodExpression.body = this.body.copyInline(context, true);
        }
        return inlineMethodExpression;
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        super.code(environment, context, assembler);
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        CodeContext codeContext = new CodeContext(context, this);
        this.body.code(environment, codeContext, assembler);
        assembler.add(codeContext.breakLabel);
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print("(" + opNames[this.op] + "\n");
        this.body.print(printStream, 1);
        printStream.print(")");
    }
}

