/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import sun.tools.java.ClassNotFound;
import sun.tools.java.CompilerError;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.Context;
import sun.tools.tree.ConvertExpression;
import sun.tools.tree.Expression;

public class Node
implements Constants,
Cloneable {
    int op;
    long where;

    Node(int n, long l) {
        this.op = n;
        this.where = l;
    }

    public int getOp() {
        return this.op;
    }

    public long getWhere() {
        return this.where;
    }

    public Expression convert(Environment environment, Context context, Type type, Expression expression) {
        if (expression.type.isType(13) || type.isType(13)) {
            return expression;
        }
        if (expression.type.equals(type)) {
            return expression;
        }
        try {
            if (expression.fitsType(environment, context, type)) {
                return new ConvertExpression(this.where, type, expression);
            }
            if (environment.explicitCast(expression.type, type)) {
                environment.error(this.where, "explicit.cast.needed", opNames[this.op], expression.type, type);
                return new ConvertExpression(this.where, type, expression);
            }
        } catch (ClassNotFound classNotFound) {
            environment.error(this.where, "class.not.found", classNotFound.name, opNames[this.op]);
        }
        environment.error(this.where, "incompatible.type", opNames[this.op], expression.type, type);
        return new ConvertExpression(this.where, Type.tError, expression);
    }

    public void print(PrintStream printStream) {
        throw new CompilerError("print");
    }

    public Object clone() {
        try {
            return super.clone();
        } catch (CloneNotSupportedException cloneNotSupportedException) {
            throw (InternalError)new InternalError().initCause(cloneNotSupportedException);
        }
    }

    public String toString() {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        this.print(new PrintStream(byteArrayOutputStream));
        return byteArrayOutputStream.toString();
    }
}

