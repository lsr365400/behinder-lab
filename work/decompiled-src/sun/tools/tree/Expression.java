/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.asm.Label;
import sun.tools.java.AmbiguousMember;
import sun.tools.java.ClassDeclaration;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.CompilerError;
import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.java.MemberDefinition;
import sun.tools.java.Type;
import sun.tools.tree.ConditionVars;
import sun.tools.tree.ConstantExpression;
import sun.tools.tree.Context;
import sun.tools.tree.FieldUpdater;
import sun.tools.tree.IncDecExpression;
import sun.tools.tree.Node;
import sun.tools.tree.UnaryExpression;
import sun.tools.tree.Vset;

public class Expression
extends Node {
    Type type;

    Expression(int n, long l, Type type) {
        super(n, l);
        this.type = type;
    }

    public Expression getImplementation() {
        return this;
    }

    public Type getType() {
        return this.type;
    }

    int precedence() {
        return this.op < opPrecedence.length ? opPrecedence[this.op] : 100;
    }

    public Expression order() {
        return this;
    }

    public boolean isConstant() {
        return false;
    }

    public Object getValue() {
        return null;
    }

    public boolean equals(int n) {
        return false;
    }

    public boolean equals(boolean bl) {
        return false;
    }

    public boolean equals(Identifier identifier) {
        return false;
    }

    public boolean equals(String string) {
        return false;
    }

    public boolean isNull() {
        return false;
    }

    public boolean isNonNull() {
        return false;
    }

    public boolean equalsDefault() {
        return false;
    }

    Type toType(Environment environment, Context context) {
        environment.error(this.where, "invalid.type.expr");
        return Type.tError;
    }

    public boolean fitsType(Environment environment, Context context, Type type) {
        try {
            Expression expression;
            if (environment.isMoreSpecific(this.type, type)) {
                return true;
            }
            if (this.type.isType(4) && this.isConstant() && context != null && (expression = this.inlineValue(environment, context)) != this && expression instanceof ConstantExpression) {
                return expression.fitsType(environment, context, type);
            }
            return false;
        } catch (ClassNotFound classNotFound) {
            return false;
        }
    }

    @Deprecated
    public boolean fitsType(Environment environment, Type type) {
        return this.fitsType(environment, null, type);
    }

    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        return vset;
    }

    public Vset checkInitializer(Environment environment, Context context, Vset vset, Type type, Hashtable hashtable) {
        return this.checkValue(environment, context, vset, hashtable);
    }

    public Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        throw new CompilerError("check failed");
    }

    public Vset checkLHS(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        environment.error(this.where, "invalid.lhs.assignment");
        this.type = Type.tError;
        return vset;
    }

    public FieldUpdater getAssigner(Environment environment, Context context) {
        throw new CompilerError("getAssigner lhs");
    }

    public FieldUpdater getUpdater(Environment environment, Context context) {
        throw new CompilerError("getUpdater lhs");
    }

    public Vset checkAssignOp(Environment environment, Context context, Vset vset, Hashtable hashtable, Expression expression) {
        if (expression instanceof IncDecExpression) {
            environment.error(this.where, "invalid.arg", opNames[expression.op]);
        } else {
            environment.error(this.where, "invalid.lhs.assignment");
        }
        this.type = Type.tError;
        return vset;
    }

    public Vset checkAmbigName(Environment environment, Context context, Vset vset, Hashtable hashtable, UnaryExpression unaryExpression) {
        return this.checkValue(environment, context, vset, hashtable);
    }

    public ConditionVars checkCondition(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        ConditionVars conditionVars = new ConditionVars();
        this.checkCondition(environment, context, vset, hashtable, conditionVars);
        return conditionVars;
    }

    public void checkCondition(Environment environment, Context context, Vset vset, Hashtable hashtable, ConditionVars conditionVars) {
        conditionVars.vsTrue = conditionVars.vsFalse = this.checkValue(environment, context, vset, hashtable);
        conditionVars.vsFalse = conditionVars.vsFalse.copy();
    }

    Expression eval() {
        return this;
    }

    Expression simplify() {
        return this;
    }

    public Expression inline(Environment environment, Context context) {
        return null;
    }

    public Expression inlineValue(Environment environment, Context context) {
        return this;
    }

    protected StringBuffer inlineValueSB(Environment environment, Context context, StringBuffer stringBuffer) {
        Expression expression = this.inlineValue(environment, context);
        Object object = expression.getValue();
        if (object == null && !expression.isNull()) {
            return null;
        }
        if (this.type == Type.tChar) {
            stringBuffer.append((char)((Integer)object).intValue());
        } else if (this.type == Type.tBoolean) {
            stringBuffer.append((Integer)object != 0);
        } else {
            stringBuffer.append(object);
        }
        return stringBuffer;
    }

    public Expression inlineLHS(Environment environment, Context context) {
        return null;
    }

    public int costInline(int n, Environment environment, Context context) {
        return 1;
    }

    void codeBranch(Environment environment, Context context, Assembler assembler, Label label, boolean bl) {
        if (!this.type.isType(0)) {
            throw new CompilerError("codeBranch " + opNames[this.op]);
        }
        this.codeValue(environment, context, assembler);
        assembler.add(this.where, bl ? 154 : 153, label, bl);
    }

    public void codeValue(Environment environment, Context context, Assembler assembler) {
        if (!this.type.isType(0)) {
            throw new CompilerError("codeValue");
        }
        Label label = new Label();
        Label label2 = new Label();
        this.codeBranch(environment, context, assembler, label, true);
        assembler.add(true, this.where, 18, new Integer(0));
        assembler.add(true, this.where, 167, label2);
        assembler.add(label);
        assembler.add(true, this.where, 18, new Integer(1));
        assembler.add(label2);
    }

    public void code(Environment environment, Context context, Assembler assembler) {
        this.codeValue(environment, context, assembler);
        switch (this.type.getTypeCode()) {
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

    int codeLValue(Environment environment, Context context, Assembler assembler) {
        this.print(System.out);
        throw new CompilerError("invalid lhs");
    }

    void codeLoad(Environment environment, Context context, Assembler assembler) {
        this.print(System.out);
        throw new CompilerError("invalid load");
    }

    void codeStore(Environment environment, Context context, Assembler assembler) {
        this.print(System.out);
        throw new CompilerError("invalid store");
    }

    void ensureString(Environment environment, Context context, Assembler assembler) throws ClassNotFound, AmbiguousMember {
        if (this.type == Type.tString && this.isNonNull()) {
            return;
        }
        ClassDefinition classDefinition = context.field.getClassDefinition();
        ClassDeclaration classDeclaration = environment.getClassDeclaration(Type.tString);
        ClassDefinition classDefinition2 = classDeclaration.getClassDefinition(environment);
        if (this.type.inMask(1792)) {
            MemberDefinition memberDefinition;
            Type[] typeArray;
            if (this.type != Type.tString) {
                typeArray = new Type[]{Type.tObject};
                memberDefinition = classDefinition2.matchMethod(environment, classDefinition, idValueOf, typeArray);
                assembler.add(this.where, 184, memberDefinition);
            }
            if (!this.type.inMask(768)) {
                typeArray = new Type[]{Type.tString};
                memberDefinition = classDefinition2.matchMethod(environment, classDefinition, idValueOf, typeArray);
                assembler.add(this.where, 184, memberDefinition);
            }
        } else {
            Type[] typeArray = new Type[]{this.type};
            MemberDefinition memberDefinition = classDefinition2.matchMethod(environment, classDefinition, idValueOf, typeArray);
            assembler.add(this.where, 184, memberDefinition);
        }
    }

    void codeAppend(Environment environment, Context context, Assembler assembler, ClassDeclaration classDeclaration, boolean bl) throws ClassNotFound, AmbiguousMember {
        ClassDefinition classDefinition = context.field.getClassDefinition();
        ClassDefinition classDefinition2 = classDeclaration.getClassDefinition(environment);
        if (bl) {
            MemberDefinition memberDefinition;
            assembler.add(this.where, 187, classDeclaration);
            assembler.add(this.where, 89);
            if (this.equals("")) {
                memberDefinition = classDefinition2.matchMethod(environment, classDefinition, idInit);
            } else {
                this.codeValue(environment, context, assembler);
                this.ensureString(environment, context, assembler);
                Type[] typeArray = new Type[]{Type.tString};
                memberDefinition = classDefinition2.matchMethod(environment, classDefinition, idInit, typeArray);
            }
            assembler.add(this.where, 183, memberDefinition);
        } else {
            this.codeValue(environment, context, assembler);
            Type[] typeArray = new Type[]{this.type.inMask(1792) && this.type != Type.tString ? Type.tObject : this.type};
            MemberDefinition memberDefinition = classDefinition2.matchMethod(environment, classDefinition, idAppend, typeArray);
            assembler.add(this.where, 182, memberDefinition);
        }
    }

    void codeDup(Environment environment, Context context, Assembler assembler, int n, int n2) {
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

    void codeConversion(Environment environment, Context context, Assembler assembler, Type type, Type type2) {
        int n = type.getTypeCode();
        int n2 = type2.getTypeCode();
        switch (n2) {
            case 0: {
                if (n != 0) break;
                return;
            }
            case 1: {
                if (n != 1) {
                    this.codeConversion(environment, context, assembler, type, Type.tInt);
                    assembler.add(this.where, 145);
                }
                return;
            }
            case 2: {
                if (n != 2) {
                    this.codeConversion(environment, context, assembler, type, Type.tInt);
                    assembler.add(this.where, 146);
                }
                return;
            }
            case 3: {
                if (n != 3) {
                    this.codeConversion(environment, context, assembler, type, Type.tInt);
                    assembler.add(this.where, 147);
                }
                return;
            }
            case 4: {
                switch (n) {
                    case 1: 
                    case 2: 
                    case 3: 
                    case 4: {
                        return;
                    }
                    case 5: {
                        assembler.add(this.where, 136);
                        return;
                    }
                    case 6: {
                        assembler.add(this.where, 139);
                        return;
                    }
                    case 7: {
                        assembler.add(this.where, 142);
                        return;
                    }
                }
                break;
            }
            case 5: {
                switch (n) {
                    case 1: 
                    case 2: 
                    case 3: 
                    case 4: {
                        assembler.add(this.where, 133);
                        return;
                    }
                    case 5: {
                        return;
                    }
                    case 6: {
                        assembler.add(this.where, 140);
                        return;
                    }
                    case 7: {
                        assembler.add(this.where, 143);
                        return;
                    }
                }
                break;
            }
            case 6: {
                switch (n) {
                    case 1: 
                    case 2: 
                    case 3: 
                    case 4: {
                        assembler.add(this.where, 134);
                        return;
                    }
                    case 5: {
                        assembler.add(this.where, 137);
                        return;
                    }
                    case 6: {
                        return;
                    }
                    case 7: {
                        assembler.add(this.where, 144);
                        return;
                    }
                }
                break;
            }
            case 7: {
                switch (n) {
                    case 1: 
                    case 2: 
                    case 3: 
                    case 4: {
                        assembler.add(this.where, 135);
                        return;
                    }
                    case 5: {
                        assembler.add(this.where, 138);
                        return;
                    }
                    case 6: {
                        assembler.add(this.where, 141);
                        return;
                    }
                    case 7: {
                        return;
                    }
                }
                break;
            }
            case 10: {
                switch (n) {
                    case 8: {
                        return;
                    }
                    case 9: 
                    case 10: {
                        try {
                            if (!environment.implicitCast(type, type2)) {
                                assembler.add(this.where, 192, environment.getClassDeclaration(type2));
                            }
                        } catch (ClassNotFound classNotFound) {
                            throw new CompilerError(classNotFound);
                        }
                        return;
                    }
                }
                break;
            }
            case 9: {
                switch (n) {
                    case 8: {
                        return;
                    }
                    case 9: 
                    case 10: {
                        try {
                            if (!environment.implicitCast(type, type2)) {
                                assembler.add(this.where, 192, type2);
                            }
                            return;
                        } catch (ClassNotFound classNotFound) {
                            throw new CompilerError(classNotFound);
                        }
                    }
                }
            }
        }
        throw new CompilerError("codeConversion: " + n + ", " + n2);
    }

    public Expression firstConstructor() {
        return null;
    }

    public Expression copyInline(Context context) {
        return (Expression)this.clone();
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print(opNames[this.op]);
    }
}

