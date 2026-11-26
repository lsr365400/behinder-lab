/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import sun.tools.java.Type;
import sun.tools.tree.IntegerExpression;

public class IntExpression
extends IntegerExpression {
    public IntExpression(long l, int n) {
        super(65, l, Type.tInt, n);
    }

    public boolean equals(Object object) {
        if (object != null && object instanceof IntExpression) {
            return this.value == ((IntExpression)object).value;
        }
        return false;
    }

    public int hashCode() {
        return this.value;
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print(this.value);
    }
}

