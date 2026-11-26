/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Assembler;
import sun.tools.java.AmbiguousMember;
import sun.tools.java.ClassDeclaration;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.CompilerError;
import sun.tools.java.Environment;
import sun.tools.java.MemberDefinition;
import sun.tools.java.Type;
import sun.tools.tree.AssignOpExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;

public class AssignAddExpression
extends AssignOpExpression {
    public AssignAddExpression(long l, Expression expression, Expression expression2) {
        super(5, l, expression, expression2);
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return this.type.isType(10) ? 25 : super.costInline(n, environment, context);
    }

    @Override
    void code(Environment environment, Context context, Assembler assembler, boolean bl) {
        if (this.itype.isType(10)) {
            try {
                Type[] typeArray = new Type[]{Type.tString};
                ClassDeclaration classDeclaration = environment.getClassDeclaration(idJavaLangStringBuffer);
                if (this.updater == null) {
                    assembler.add(this.where, 187, classDeclaration);
                    assembler.add(this.where, 89);
                    int n = this.left.codeLValue(environment, context, assembler);
                    this.codeDup(environment, context, assembler, n, 2);
                    this.left.codeLoad(environment, context, assembler);
                    this.left.ensureString(environment, context, assembler);
                    ClassDefinition classDefinition = context.field.getClassDefinition();
                    MemberDefinition memberDefinition = classDeclaration.getClassDefinition(environment).matchMethod(environment, classDefinition, idInit, typeArray);
                    assembler.add(this.where, 183, memberDefinition);
                    this.right.codeAppend(environment, context, assembler, classDeclaration, false);
                    memberDefinition = classDeclaration.getClassDefinition(environment).matchMethod(environment, classDefinition, idToString);
                    assembler.add(this.where, 182, memberDefinition);
                    if (bl) {
                        this.codeDup(environment, context, assembler, Type.tString.stackSize(), n);
                    }
                    this.left.codeStore(environment, context, assembler);
                }
                this.updater.startUpdate(environment, context, assembler, false);
                this.left.ensureString(environment, context, assembler);
                assembler.add(this.where, 187, classDeclaration);
                assembler.add(this.where, 90);
                assembler.add(this.where, 95);
                ClassDefinition classDefinition = context.field.getClassDefinition();
                MemberDefinition memberDefinition = classDeclaration.getClassDefinition(environment).matchMethod(environment, classDefinition, idInit, typeArray);
                assembler.add(this.where, 183, memberDefinition);
                this.right.codeAppend(environment, context, assembler, classDeclaration, false);
                memberDefinition = classDeclaration.getClassDefinition(environment).matchMethod(environment, classDefinition, idToString);
                assembler.add(this.where, 182, memberDefinition);
                this.updater.finishUpdate(environment, context, assembler, bl);
            } catch (ClassNotFound classNotFound) {
                throw new CompilerError(classNotFound);
            } catch (AmbiguousMember ambiguousMember) {
                throw new CompilerError(ambiguousMember);
            }
        } else {
            super.code(environment, context, assembler, bl);
        }
    }

    @Override
    void codeOperation(Environment environment, Context context, Assembler assembler) {
        assembler.add(this.where, 96 + this.itype.getTypeCodeOffset());
    }
}

