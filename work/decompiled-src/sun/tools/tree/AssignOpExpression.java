/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.java.CompilerError;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.BinaryAssignExpression;
import sun.tools.tree.Context;
import sun.tools.tree.ConvertExpression;
import sun.tools.tree.Expression;
import sun.tools.tree.FieldUpdater;
import sun.tools.tree.IdentifierExpression;
import sun.tools.tree.IntExpression;
import sun.tools.tree.LocalMember;
import sun.tools.tree.Vset;

public abstract class AssignOpExpression
extends BinaryAssignExpression {
    protected Type itype;
    final int NOINC = Integer.MAX_VALUE;
    protected FieldUpdater updater = null;

    public AssignOpExpression(int n, long l, Expression expression, Expression expression2) {
        super(n, l, expression, expression2);
    }

    @Override
    final void selectType(Environment environment, Context context, int n) {
        Type type = null;
        switch (this.op) {
            case 5: {
                if (this.left.type == Type.tString) {
                    if (this.right.type == Type.tVoid) {
                        environment.error(this.where, "incompatible.type", opNames[this.op], Type.tVoid, Type.tString);
                        this.type = Type.tError;
                    } else {
                        this.type = this.itype = Type.tString;
                    }
                    return;
                }
            }
            case 2: 
            case 3: 
            case 4: 
            case 6: {
                if ((n & 0x80) != 0) {
                    this.itype = Type.tDouble;
                    break;
                }
                if ((n & 0x40) != 0) {
                    this.itype = Type.tFloat;
                    break;
                }
                if ((n & 0x20) != 0) {
                    this.itype = Type.tLong;
                    break;
                }
                this.itype = Type.tInt;
                break;
            }
            case 10: 
            case 11: 
            case 12: {
                if ((n & 1) != 0) {
                    this.itype = Type.tBoolean;
                    break;
                }
                if ((n & 0x20) != 0) {
                    this.itype = Type.tLong;
                    break;
                }
                this.itype = Type.tInt;
                break;
            }
            case 7: 
            case 8: 
            case 9: {
                type = Type.tInt;
                if (this.right.type.inMask(62)) {
                    this.right = new ConvertExpression(this.where, Type.tInt, this.right);
                }
                if (this.left.type == Type.tLong) {
                    this.itype = Type.tLong;
                    break;
                }
                this.itype = Type.tInt;
                break;
            }
            default: {
                throw new CompilerError("Bad assignOp type: " + this.op);
            }
        }
        if (type == null) {
            type = this.itype;
        }
        this.right = this.convert(environment, context, type, this.right);
        this.type = this.left.type;
    }

    int getIncrement() {
        if (this.left.op == 60 && this.type.isType(4) && this.right.op == 65 && (this.op == 5 || this.op == 6) && ((IdentifierExpression)this.left).field.isLocal()) {
            int n = ((IntExpression)this.right).value;
            if (this.op == 6) {
                n = -n;
            }
            if (n == (short)n) {
                return n;
            }
        }
        return Integer.MAX_VALUE;
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        vset = this.left.checkAssignOp(environment, context, vset, hashtable, this);
        vset = this.right.checkValue(environment, context, vset, hashtable);
        int n = this.left.type.getTypeMask() | this.right.type.getTypeMask();
        if ((n & 0x2000) != 0) {
            return vset;
        }
        this.selectType(environment, context, n);
        if (!this.type.isType(13)) {
            this.convert(environment, context, this.itype, this.left);
        }
        this.updater = this.left.getUpdater(environment, context);
        return vset;
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        this.left = this.left.inlineValue(environment, context);
        this.right = this.right.inlineValue(environment, context);
        if (this.updater != null) {
            this.updater = this.updater.inline(environment, context);
        }
        return this;
    }

    @Override
    public Expression copyInline(Context context) {
        AssignOpExpression assignOpExpression = (AssignOpExpression)this.clone();
        assignOpExpression.left = this.left.copyInline(context);
        assignOpExpression.right = this.right.copyInline(context);
        if (this.updater != null) {
            assignOpExpression.updater = this.updater.copyInline(context);
        }
        return assignOpExpression;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        if (this.updater == null) {
            return this.getIncrement() != Integer.MAX_VALUE ? 3 : this.right.costInline(n, environment, context) + this.left.costInline(n, environment, context) + 4;
        }
        return this.right.costInline(n, environment, context) + this.updater.costInline(n, environment, context, true) + 1;
    }

    void code(Environment environment, Context context, Assembler assembler, boolean bl) {
        int n = this.getIncrement();
        if (n != Integer.MAX_VALUE && this.updater == null) {
            int n2 = ((LocalMember)((IdentifierExpression)this.left).field).number;
            int[] nArray = new int[]{n2, n};
            assembler.add(this.where, 132, nArray);
            if (bl) {
                this.left.codeValue(environment, context, assembler);
            }
            return;
        }
        if (this.updater == null) {
            int n3 = this.left.codeLValue(environment, context, assembler);
            this.codeDup(environment, context, assembler, n3, 0);
            this.left.codeLoad(environment, context, assembler);
            this.codeConversion(environment, context, assembler, this.left.type, this.itype);
            this.right.codeValue(environment, context, assembler);
            this.codeOperation(environment, context, assembler);
            this.codeConversion(environment, context, assembler, this.itype, this.type);
            if (bl) {
                this.codeDup(environment, context, assembler, this.type.stackSize(), n3);
            }
            this.left.codeStore(environment, context, assembler);
        } else {
            this.updater.startUpdate(environment, context, assembler, false);
            this.codeConversion(environment, context, assembler, this.left.type, this.itype);
            this.right.codeValue(environment, context, assembler);
            this.codeOperation(environment, context, assembler);
            this.codeConversion(environment, context, assembler, this.itype, this.type);
            this.updater.finishUpdate(environment, context, assembler, bl);
        }
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        this.code(environment, context, assembler, true);
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        this.code(environment, context, assembler, false);
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print("(" + opNames[this.op] + " ");
        this.left.print(printStream);
        printStream.print(" ");
        this.right.print(printStream);
        printStream.print(")");
    }
}

