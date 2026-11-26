/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.tree.CheckContext;
import sun.tools.tree.CodeContext;
import sun.tools.tree.Context;
import sun.tools.tree.Statement;
import sun.tools.tree.Vset;

public class ContinueStatement
extends Statement {
    Identifier lbl;

    public ContinueStatement(long l, Identifier identifier) {
        super(99, l);
        this.lbl = identifier;
    }

    @Override
    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        this.checkLabel(environment, context);
        this.reach(environment, vset);
        CheckContext checkContext = (CheckContext)new CheckContext(context, this).getContinueContext(this.lbl);
        if (checkContext != null) {
            switch (checkContext.node.op) {
                case 92: 
                case 93: 
                case 94: {
                    if (checkContext.frameNumber != context.frameNumber) {
                        environment.error(this.where, "branch.to.uplevel", this.lbl);
                    }
                    checkContext.vsContinue = checkContext.vsContinue.join(vset);
                    break;
                }
                default: {
                    environment.error(this.where, "invalid.continue");
                    break;
                }
            }
        } else if (this.lbl != null) {
            environment.error(this.where, "label.not.found", this.lbl);
        } else {
            environment.error(this.where, "invalid.continue");
        }
        CheckContext checkContext2 = context.getTryExitContext();
        if (checkContext2 != null) {
            checkContext2.vsTryExit = checkContext2.vsTryExit.join(vset);
        }
        return DEAD_END;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return 1;
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        CodeContext codeContext = (CodeContext)context.getContinueContext(this.lbl);
        this.codeFinally(environment, context, assembler, codeContext, null);
        assembler.add(this.where, 167, codeContext.contLabel);
    }

    @Override
    public void print(PrintStream printStream, int n) {
        super.print(printStream, n);
        printStream.print("continue");
        if (this.lbl != null) {
            printStream.print(" " + this.lbl);
        }
        printStream.print(";");
    }
}

