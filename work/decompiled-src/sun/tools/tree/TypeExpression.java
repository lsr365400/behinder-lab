/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.UnaryExpression;
import sun.tools.tree.Vset;

public class TypeExpression
extends Expression {
    public TypeExpression(long l, Type type) {
        super(147, l, type);
    }

    @Override
    Type toType(Environment environment, Context context) {
        return this.type;
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        environment.error(this.where, "invalid.term");
        this.type = Type.tError;
        return vset;
    }

    @Override
    public Vset checkAmbigName(Environment environment, Context context, Vset vset, Hashtable hashtable, UnaryExpression unaryExpression) {
        return vset;
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        return null;
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print(this.type.toString());
    }
}

