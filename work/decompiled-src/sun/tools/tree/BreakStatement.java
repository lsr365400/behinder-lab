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

public class BreakStatement
extends Statement {
    Identifier lbl;

    public BreakStatement(long l, Identifier identifier) {
        super(98, l);
        this.lbl = identifier;
    }

    @Override
    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        this.reach(environment, vset);
        this.checkLabel(environment, context);
        CheckContext checkContext = (CheckContext)new CheckContext(context, this).getBreakContext(this.lbl);
        if (checkContext != null) {
            if (checkContext.frameNumber != context.frameNumber) {
                environment.error(this.where, "branch.to.uplevel", this.lbl);
            }
            checkContext.vsBreak = checkContext.vsBreak.join(vset);
        } else if (this.lbl != null) {
            environment.error(this.where, "label.not.found", this.lbl);
        } else {
            environment.error(this.where, "invalid.break");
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
        CodeContext codeContext = new CodeContext(context, this);
        CodeContext codeContext2 = (CodeContext)codeContext.getBreakContext(this.lbl);
        this.codeFinally(environment, context, assembler, codeContext2, null);
        assembler.add(this.where, 167, codeContext2.breakLabel);
        assembler.add(codeContext.breakLabel);
    }

    @Override
    public void print(PrintStream printStream, int n) {
        super.print(printStream, n);
        printStream.print("break");
        if (this.lbl != null) {
            printStream.print(" " + this.lbl);
        }
        printStream.print(";");
    }
}

