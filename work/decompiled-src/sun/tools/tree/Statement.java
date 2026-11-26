/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.asm.Label;
import sun.tools.java.CompilerError;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.java.Type;
import sun.tools.tree.CheckContext;
import sun.tools.tree.CodeContext;
import sun.tools.tree.CompoundStatement;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.FinallyStatement;
import sun.tools.tree.IdentifierExpression;
import sun.tools.tree.Node;
import sun.tools.tree.Vset;

public class Statement
extends Node {
    public static final Vset DEAD_END = Vset.DEAD_END;
    Identifier[] labels = null;
    public static final Statement empty = new Statement(105, 0L);
    public static final int MAXINLINECOST = Integer.getInteger("javac.maxinlinecost", 30);

    Statement(int n, long l) {
        super(n, l);
    }

    public static Statement insertStatement(Statement statement, Statement statement2) {
        if (statement2 == null) {
            statement2 = statement;
        } else if (statement2 instanceof CompoundStatement) {
            ((CompoundStatement)statement2).insertStatement(statement);
        } else {
            Statement[] statementArray = new Statement[]{statement, statement2};
            statement2 = new CompoundStatement(statement.getWhere(), statementArray);
        }
        return statement2;
    }

    public void setLabel(Environment environment, Expression expression) {
        if (expression.op == 60) {
            if (this.labels == null) {
                this.labels = new Identifier[1];
            } else {
                Identifier[] identifierArray = new Identifier[this.labels.length + 1];
                System.arraycopy(this.labels, 0, identifierArray, 1, this.labels.length);
                this.labels = identifierArray;
            }
            this.labels[0] = ((IdentifierExpression)expression).id;
        } else {
            environment.error(expression.where, "invalid.label");
        }
    }

    public Vset checkMethod(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        CheckContext checkContext = new CheckContext(context, new Statement(47, 0L));
        context = checkContext;
        vset = this.check(environment, context, vset, hashtable);
        if (!context.field.getType().getReturnType().isType(11) && !vset.isDeadEnd()) {
            environment.error(context.field.getWhere(), "return.required.at.end", context.field);
        }
        vset = vset.join(checkContext.vsBreak);
        return vset;
    }

    Vset checkDeclaration(Environment environment, Context context, Vset vset, int n, Type type, Hashtable hashtable) {
        throw new CompilerError("checkDeclaration");
    }

    protected void checkLabel(Environment environment, Context context) {
        if (this.labels != null) {
            block0: for (int i = 0; i < this.labels.length; ++i) {
                for (int j = i + 1; j < this.labels.length; ++j) {
                    if (this.labels[i] != this.labels[j]) continue;
                    environment.error(this.where, "nested.duplicate.label", this.labels[i]);
                    continue block0;
                }
                CheckContext checkContext = (CheckContext)context.getLabelContext(this.labels[i]);
                if (checkContext == null || checkContext.frameNumber != context.frameNumber) continue;
                environment.error(this.where, "nested.duplicate.label", this.labels[i]);
            }
        }
    }

    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        throw new CompilerError("check");
    }

    Vset checkBlockStatement(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        return this.check(environment, context, vset, hashtable);
    }

    Vset reach(Environment environment, Vset vset) {
        if (vset.isDeadEnd()) {
            environment.error(this.where, "stat.not.reached");
            vset = vset.clearDeadEnd();
        }
        return vset;
    }

    public Statement inline(Environment environment, Context context) {
        return this;
    }

    public Statement eliminate(Environment environment, Statement statement) {
        if (statement != null && this.labels != null) {
            Statement[] statementArray = new Statement[]{statement};
            statement = new CompoundStatement(this.where, statementArray);
            statement.labels = this.labels;
        }
        return statement;
    }

    public void code(Environment environment, Context context, Assembler assembler) {
        throw new CompilerError("code");
    }

    void codeFinally(Environment environment, Context context, Assembler assembler, Context context2, Type type) {
        Constants constants;
        Integer n = null;
        boolean bl = false;
        boolean bl2 = false;
        Constants constants2 = context;
        while (constants2 != null && constants2 != context2) {
            if (constants2.node != null) {
                if (constants2.node.op == 126) {
                    bl = true;
                } else if (constants2.node.op == 103 && ((CodeContext)constants2).contLabel != null) {
                    bl = true;
                    constants = (FinallyStatement)constants2.node;
                    if (!((FinallyStatement)constants).finallyCanFinish) {
                        bl2 = true;
                        break;
                    }
                }
            }
            constants2 = constants2.prev;
        }
        if (!bl) {
            return;
        }
        if (type != null) {
            constants2 = context.field.getClassDefinition();
            if (!bl2) {
                constants = context.getLocalField(idFinallyReturnValue);
                n = new Integer(constants.number);
                assembler.add(this.where, 54 + type.getTypeCodeOffset(), n);
            } else {
                switch (context.field.getType().getReturnType().getTypeCode()) {
                    case 11: {
                        break;
                    }
                    case 5: 
                    case 7: {
                        assembler.add(this.where, 88);
                        break;
                    }
                    default: {
                        assembler.add(this.where, 87);
                    }
                }
            }
        }
        constants2 = context;
        while (constants2 != null && constants2 != context2) {
            if (constants2.node != null) {
                if (constants2.node.op == 126) {
                    assembler.add(this.where, 168, ((CodeContext)constants2).contLabel);
                } else if (constants2.node.op == 103 && ((CodeContext)constants2).contLabel != null) {
                    constants = (FinallyStatement)constants2.node;
                    Label label = ((CodeContext)constants2).contLabel;
                    if (((FinallyStatement)constants).finallyCanFinish) {
                        assembler.add(this.where, 168, label);
                    } else {
                        assembler.add(this.where, 167, label);
                        break;
                    }
                }
            }
            constants2 = constants2.prev;
        }
        if (n != null) {
            assembler.add(this.where, 21 + type.getTypeCodeOffset(), n);
        }
    }

    public boolean hasLabel(Identifier identifier) {
        Identifier[] identifierArray = this.labels;
        if (identifierArray != null) {
            int n = identifierArray.length;
            while (--n >= 0) {
                if (!identifierArray[n].equals(identifier)) continue;
                return true;
            }
        }
        return false;
    }

    public Expression firstConstructor() {
        return null;
    }

    public Statement copyInline(Context context, boolean bl) {
        return (Statement)this.clone();
    }

    public int costInline(int n, Environment environment, Context context) {
        return n;
    }

    void printIndent(PrintStream printStream, int n) {
        for (int i = 0; i < n; ++i) {
            printStream.print("    ");
        }
    }

    public void print(PrintStream printStream, int n) {
        if (this.labels != null) {
            int n2 = this.labels.length;
            while (--n2 >= 0) {
                printStream.print(this.labels[n2] + ": ");
            }
        }
    }

    @Override
    public void print(PrintStream printStream) {
        this.print(printStream, 0);
    }
}

