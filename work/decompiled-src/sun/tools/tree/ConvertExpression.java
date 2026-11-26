/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.java.ClassNotFound;
import sun.tools.java.CompilerError;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.ByteExpression;
import sun.tools.tree.CharExpression;
import sun.tools.tree.Context;
import sun.tools.tree.DoubleExpression;
import sun.tools.tree.Expression;
import sun.tools.tree.FloatExpression;
import sun.tools.tree.IntExpression;
import sun.tools.tree.IntegerExpression;
import sun.tools.tree.LongExpression;
import sun.tools.tree.ShortExpression;
import sun.tools.tree.UnaryExpression;
import sun.tools.tree.Vset;

public class ConvertExpression
extends UnaryExpression {
    public ConvertExpression(long l, Type type, Expression expression) {
        super(55, l, type, expression);
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        return this.right.checkValue(environment, context, vset, hashtable);
    }

    @Override
    Expression simplify() {
        switch (this.right.op) {
            case 62: 
            case 63: 
            case 64: 
            case 65: {
                int n = ((IntegerExpression)this.right).value;
                switch (this.type.getTypeCode()) {
                    case 1: {
                        return new ByteExpression(this.right.where, (byte)n);
                    }
                    case 2: {
                        return new CharExpression(this.right.where, (char)n);
                    }
                    case 3: {
                        return new ShortExpression(this.right.where, (short)n);
                    }
                    case 4: {
                        return new IntExpression(this.right.where, n);
                    }
                    case 5: {
                        return new LongExpression(this.right.where, (long)n);
                    }
                    case 6: {
                        return new FloatExpression(this.right.where, (float)n);
                    }
                    case 7: {
                        return new DoubleExpression(this.right.where, (double)n);
                    }
                }
                break;
            }
            case 66: {
                long l = ((LongExpression)this.right).value;
                switch (this.type.getTypeCode()) {
                    case 1: {
                        return new ByteExpression(this.right.where, (byte)l);
                    }
                    case 2: {
                        return new CharExpression(this.right.where, (char)l);
                    }
                    case 3: {
                        return new ShortExpression(this.right.where, (short)l);
                    }
                    case 4: {
                        return new IntExpression(this.right.where, (int)l);
                    }
                    case 6: {
                        return new FloatExpression(this.right.where, (float)l);
                    }
                    case 7: {
                        return new DoubleExpression(this.right.where, (double)l);
                    }
                }
                break;
            }
            case 67: {
                float f = ((FloatExpression)this.right).value;
                switch (this.type.getTypeCode()) {
                    case 1: {
                        return new ByteExpression(this.right.where, (byte)f);
                    }
                    case 2: {
                        return new CharExpression(this.right.where, (char)f);
                    }
                    case 3: {
                        return new ShortExpression(this.right.where, (short)f);
                    }
                    case 4: {
                        return new IntExpression(this.right.where, (int)f);
                    }
                    case 5: {
                        return new LongExpression(this.right.where, (long)f);
                    }
                    case 7: {
                        return new DoubleExpression(this.right.where, f);
                    }
                }
                break;
            }
            case 68: {
                double d = ((DoubleExpression)this.right).value;
                switch (this.type.getTypeCode()) {
                    case 1: {
                        return new ByteExpression(this.right.where, (byte)d);
                    }
                    case 2: {
                        return new CharExpression(this.right.where, (char)d);
                    }
                    case 3: {
                        return new ShortExpression(this.right.where, (short)d);
                    }
                    case 4: {
                        return new IntExpression(this.right.where, (int)d);
                    }
                    case 5: {
                        return new LongExpression(this.right.where, (long)d);
                    }
                    case 6: {
                        return new FloatExpression(this.right.where, (float)d);
                    }
                }
                break;
            }
        }
        return this;
    }

    @Override
    public boolean equals(int n) {
        return this.right.equals(n);
    }

    @Override
    public boolean equals(boolean bl) {
        return this.right.equals(bl);
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        if (this.right.type.inMask(1792) && this.type.inMask(1792)) {
            try {
                if (!environment.implicitCast(this.right.type, this.type)) {
                    return this.inlineValue(environment, context);
                }
            } catch (ClassNotFound classNotFound) {
                throw new CompilerError(classNotFound);
            }
        }
        return super.inline(environment, context);
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        this.right.codeValue(environment, context, assembler);
        this.codeConversion(environment, context, assembler, this.right.type, this.type);
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print("(" + opNames[this.op] + " " + this.type.toString() + " ");
        this.right.print(printStream);
        printStream.print(")");
    }
}

