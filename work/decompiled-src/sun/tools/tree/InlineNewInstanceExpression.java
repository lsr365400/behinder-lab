/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.java.MemberDefinition;
import sun.tools.java.Type;
import sun.tools.tree.CodeContext;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.LocalMember;
import sun.tools.tree.Statement;

public class InlineNewInstanceExpression
extends Expression {
    MemberDefinition field;
    Statement body;

    InlineNewInstanceExpression(long l, Type type, MemberDefinition memberDefinition, Statement statement) {
        super(151, l, type);
        this.field = memberDefinition;
        this.body = statement;
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        return this.inlineValue(environment, context);
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        if (this.body != null) {
            LocalMember localMember = (LocalMember)this.field.getArguments().elementAt(0);
            Context context2 = new Context(context, this);
            context2.declare(environment, localMember);
            this.body = this.body.inline(environment, context2);
        }
        if (this.body != null && this.body.op == 149) {
            this.body = null;
        }
        return this;
    }

    @Override
    public Expression copyInline(Context context) {
        InlineNewInstanceExpression inlineNewInstanceExpression = (InlineNewInstanceExpression)this.clone();
        inlineNewInstanceExpression.body = this.body.copyInline(context, true);
        return inlineNewInstanceExpression;
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        this.codeCommon(environment, context, assembler, false);
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        this.codeCommon(environment, context, assembler, true);
    }

    private void codeCommon(Environment environment, Context context, Assembler assembler, boolean bl) {
        assembler.add(this.where, 187, this.field.getClassDeclaration());
        if (this.body != null) {
            LocalMember localMember = (LocalMember)this.field.getArguments().elementAt(0);
            CodeContext codeContext = new CodeContext(context, this);
            codeContext.declare(environment, localMember);
            assembler.add(this.where, 58, new Integer(localMember.number));
            this.body.code(environment, codeContext, assembler);
            assembler.add(codeContext.breakLabel);
            if (bl) {
                assembler.add(this.where, 25, new Integer(localMember.number));
            }
        }
    }

    @Override
    public void print(PrintStream printStream) {
        LocalMember localMember = (LocalMember)this.field.getArguments().elementAt(0);
        printStream.println("(" + opNames[this.op] + "#" + localMember.hashCode() + "=" + this.field.hashCode());
        if (this.body != null) {
            this.body.print(printStream, 1);
        } else {
            printStream.print("<empty>");
        }
        printStream.print(")");
    }
}

