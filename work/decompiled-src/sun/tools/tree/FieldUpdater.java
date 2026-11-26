/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Assembler;
import sun.tools.java.CompilerError;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.MemberDefinition;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;

class FieldUpdater
implements Constants {
    private long where;
    private MemberDefinition field;
    private Expression base;
    private MemberDefinition getter;
    private MemberDefinition setter;
    private int depth;

    public FieldUpdater(long l, MemberDefinition memberDefinition, Expression expression, MemberDefinition memberDefinition2, MemberDefinition memberDefinition3) {
        this.where = l;
        this.field = memberDefinition;
        this.base = expression;
        this.getter = memberDefinition2;
        this.setter = memberDefinition3;
    }

    public FieldUpdater inline(Environment environment, Context context) {
        if (this.base != null) {
            this.base = this.field.isStatic() ? this.base.inline(environment, context) : this.base.inlineValue(environment, context);
        }
        return this;
    }

    public FieldUpdater copyInline(Context context) {
        return new FieldUpdater(this.where, this.field, this.base.copyInline(context), this.getter, this.setter);
    }

    public int costInline(int n, Environment environment, Context context, boolean bl) {
        int n2;
        int n3 = n2 = bl ? 7 : 3;
        if (!this.field.isStatic() && this.base != null) {
            n2 += this.base.costInline(n, environment, context);
        }
        return n2;
    }

    private void codeDup(Assembler assembler, int n, int n2) {
        switch (n) {
            case 0: {
                return;
            }
            case 1: {
                switch (n2) {
                    case 0: {
                        assembler.add(this.where, 89);
                        return;
                    }
                    case 1: {
                        assembler.add(this.where, 90);
                        return;
                    }
                    case 2: {
                        assembler.add(this.where, 91);
                        return;
                    }
                }
                break;
            }
            case 2: {
                switch (n2) {
                    case 0: {
                        assembler.add(this.where, 92);
                        return;
                    }
                    case 1: {
                        assembler.add(this.where, 93);
                        return;
                    }
                    case 2: {
                        assembler.add(this.where, 94);
                        return;
                    }
                }
            }
        }
        throw new CompilerError("can't dup: " + n + ", " + n2);
    }

    public void startUpdate(Environment environment, Context context, Assembler assembler, boolean bl) {
        if (!this.getter.isStatic() || !this.setter.isStatic()) {
            throw new CompilerError("startUpdate isStatic");
        }
        if (!this.field.isStatic()) {
            this.base.codeValue(environment, context, assembler);
            this.depth = 1;
        } else {
            if (this.base != null) {
                this.base.code(environment, context, assembler);
            }
            this.depth = 0;
        }
        this.codeDup(assembler, this.depth, 0);
        assembler.add(this.where, 184, this.getter);
        if (bl) {
            this.codeDup(assembler, this.field.getType().stackSize(), this.depth);
        }
    }

    public void finishUpdate(Environment environment, Context context, Assembler assembler, boolean bl) {
        if (bl) {
            this.codeDup(assembler, this.field.getType().stackSize(), this.depth);
        }
        assembler.add(this.where, 184, this.setter);
    }

    public void startAssign(Environment environment, Context context, Assembler assembler) {
        if (!this.setter.isStatic()) {
            throw new CompilerError("startAssign isStatic");
        }
        if (!this.field.isStatic()) {
            this.base.codeValue(environment, context, assembler);
            this.depth = 1;
        } else {
            if (this.base != null) {
                this.base.code(environment, context, assembler);
            }
            this.depth = 0;
        }
    }

    public void finishAssign(Environment environment, Context context, Assembler assembler, boolean bl) {
        if (bl) {
            this.codeDup(assembler, this.field.getType().stackSize(), this.depth);
        }
        assembler.add(this.where, 184, this.setter);
    }
}

