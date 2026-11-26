/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import sun.tools.java.Type;
import sun.tools.tree.IntegerExpression;

public class CharExpression
extends IntegerExpression {
    public CharExpression(long l, char c) {
        super(63, l, Type.tChar, c);
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print(this.value + "c");
    }
}

