/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import sun.tools.java.Type;
import sun.tools.tree.IntegerExpression;

public class ShortExpression
extends IntegerExpression {
    public ShortExpression(long l, short s) {
        super(64, l, Type.tShort, s);
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print(this.value + "s");
    }
}

