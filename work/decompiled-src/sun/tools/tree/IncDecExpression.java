/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.java.CompilerError;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.FieldUpdater;
import sun.tools.tree.IdentifierExpression;
import sun.tools.tree.LocalMember;
import sun.tools.tree.UnaryExpression;
import sun.tools.tree.Vset;

public class IncDecExpression
extends UnaryExpression {
    private FieldUpdater updater = null;

    public IncDecExpression(int n, long l, Expression expression) {
        super(n, l, expression.type, expression);
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        vset = this.right.checkAssignOp(environment, context, vset, hashtable, this);
        if (this.right.type.inMask(254)) {
            this.type = this.right.type;
        } else {
            if (!this.right.type.isType(13)) {
                environment.error(this.where, "invalid.arg.type", this.right.type, opNames[this.op]);
            }
            this.type = Type.tError;
        }
        this.updater = this.right.getUpdater(environment, context);
        return vset;
    }

    @Override
    public Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        return this.checkValue(environment, context, vset, hashtable);
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        return this.inlineValue(environment, context);
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        this.right = this.right.inlineValue(environment, context);
        if (this.updater != null) {
            this.updater = this.updater.inline(environment, context);
        }
        return this;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        if (this.updater == null) {
            if (this.right.op == 60 && this.type.isType(4) && ((IdentifierExpression)this.right).field.isLocal()) {
                return 3;
            }
            return this.right.costInline(n, environment, context) + 4;
        }
        return this.updater.costInline(n, environment, context, true) + 1;
    }

    private void codeIncDecOp(Assembler assembler, boolean bl) {
        switch (this.type.getTypeCode()) {
            case 1: {
                assembler.add(this.where, 18, new Integer(1));
                assembler.add(this.where, bl ? 96 : 100);
                assembler.add(this.where, 145);
                break;
            }
            case 3: {
                assembler.add(this.where, 18, new Integer(1));
                assembler.add(this.where, bl ? 96 : 100);
                assembler.add(this.where, 147);
                break;
            }
            case 2: {
                assembler.add(this.where, 18, new Integer(1));
                assembler.add(this.where, bl ? 96 : 100);
                assembler.add(this.where, 146);
                break;
            }
            case 4: {
                assembler.add(this.where, 18, new Integer(1));
                assembler.add(this.where, bl ? 96 : 100);
                break;
            }
            case 5: {
                assembler.add(this.where, 20, new Long(1L));
                assembler.add(this.where, bl ? 97 : 101);
                break;
            }
            case 6: {
                assembler.add(this.where, 18, new Float(1.0f));
                assembler.add(this.where, bl ? 98 : 102);
                break;
            }
            case 7: {
                assembler.add(this.where, 20, new Double(1.0));
                assembler.add(this.where, bl ? 99 : 103);
                break;
            }
            default: {
                throw new CompilerError("invalid type");
            }
        }
    }

    void codeIncDec(Environment environment, Context context, Assembler assembler, boolean bl, boolean bl2, boolean bl3) {
        if (this.right.op == 60 && this.type.isType(4) && ((IdentifierExpression)this.right).field.isLocal() && this.updater == null) {
            if (bl3 && !bl2) {
                this.right.codeLoad(environment, context, assembler);
            }
            int n = ((LocalMember)((IdentifierExpression)this.right).field).number;
            int[] nArray = new int[]{n, bl ? 1 : -1};
            assembler.add(this.where, 132, nArray);
            if (bl3 && bl2) {
                this.right.codeLoad(environment, context, assembler);
            }
            return;
        }
        if (this.updater == null) {
            int n = this.right.codeLValue(environment, context, assembler);
            this.codeDup(environment, context, assembler, n, 0);
            this.right.codeLoad(environment, context, assembler);
            if (bl3 && !bl2) {
                this.codeDup(environment, context, assembler, this.type.stackSize(), n);
            }
            this.codeIncDecOp(assembler, bl);
            if (bl3 && bl2) {
                this.codeDup(environment, context, assembler, this.type.stackSize(), n);
            }
            this.right.codeStore(environment, context, assembler);
        } else {
            this.updater.startUpdate(environment, context, assembler, bl3 && !bl2);
            this.codeIncDecOp(assembler, bl);
            this.updater.finishUpdate(environment, context, assembler, bl3 && bl2);
        }
    }
}

