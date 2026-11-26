/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.ConstantExpression;
import sun.tools.tree.Context;

public class StringExpression
extends ConstantExpression {
    String value;

    public StringExpression(long l, String string) {
        super(69, l, Type.tString);
        this.value = string;
    }

    @Override
    public boolean equals(String string) {
        return this.value.equals(string);
    }

    @Override
    public boolean isNonNull() {
        return true;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        assembler.add(this.where, 18, this);
    }

    @Override
    public Object getValue() {
        return this.value;
    }

    public int hashCode() {
        return this.value.hashCode() ^ 0xC8D;
    }

    public boolean equals(Object object) {
        if (object != null && object instanceof StringExpression) {
            return this.value.equals(((StringExpression)object).value);
        }
        return false;
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print("\"" + this.value + "\"");
    }
}

