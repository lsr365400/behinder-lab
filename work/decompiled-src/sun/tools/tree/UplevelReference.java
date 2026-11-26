/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Assembler;
import sun.tools.java.ClassDefinition;
import sun.tools.java.CompilerError;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.java.MemberDefinition;
import sun.tools.tree.AssignExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.FieldExpression;
import sun.tools.tree.IdentifierExpression;
import sun.tools.tree.LocalMember;

public class UplevelReference
implements Constants {
    ClassDefinition client;
    LocalMember target;
    LocalMember localArgument;
    MemberDefinition localField;
    UplevelReference next;

    public UplevelReference(ClassDefinition classDefinition, LocalMember localMember) {
        Identifier identifier;
        int n;
        Constants constants;
        this.client = classDefinition;
        this.target = localMember;
        if (localMember.getName().equals(idThis)) {
            constants = localMember.getClassDefinition();
            n = 0;
            ClassDefinition classDefinition2 = constants;
            while (!classDefinition2.isTopLevel()) {
                ++n;
                classDefinition2 = classDefinition2.getOuterClass();
            }
            identifier = Identifier.lookup("this$" + n);
        } else {
            identifier = Identifier.lookup("val$" + localMember.getName());
        }
        constants = identifier;
        n = 0;
        while (true) {
            boolean bl = classDefinition.getFirstMatch(identifier) != null;
            UplevelReference uplevelReference = classDefinition.getReferences();
            while (uplevelReference != null) {
                if (uplevelReference.target.getName().equals(identifier)) {
                    bl = true;
                }
                uplevelReference = uplevelReference.next;
            }
            if (!bl) break;
            identifier = Identifier.lookup(constants + "$" + ++n);
        }
        this.localArgument = new LocalMember(localMember.getWhere(), classDefinition, 524304, localMember.getType(), identifier);
    }

    public UplevelReference insertInto(UplevelReference uplevelReference) {
        if (uplevelReference == null || this.isEarlierThan(uplevelReference)) {
            this.next = uplevelReference;
            return this;
        }
        UplevelReference uplevelReference2 = uplevelReference;
        while (uplevelReference2.next != null && !this.isEarlierThan(uplevelReference2.next)) {
            uplevelReference2 = uplevelReference2.next;
        }
        this.next = uplevelReference2.next;
        uplevelReference2.next = this;
        return uplevelReference;
    }

    public final boolean isEarlierThan(UplevelReference uplevelReference) {
        if (this.isClientOuterField()) {
            return true;
        }
        if (uplevelReference.isClientOuterField()) {
            return false;
        }
        LocalMember localMember = uplevelReference.target;
        Identifier identifier = this.target.getName();
        Identifier identifier2 = localMember.getName();
        int n = identifier.toString().compareTo(identifier2.toString());
        if (n != 0) {
            return n < 0;
        }
        Identifier identifier3 = this.target.getClassDefinition().getName();
        Identifier identifier4 = localMember.getClassDefinition().getName();
        int n2 = identifier3.toString().compareTo(identifier4.toString());
        return n2 < 0;
    }

    public final LocalMember getTarget() {
        return this.target;
    }

    public final LocalMember getLocalArgument() {
        return this.localArgument;
    }

    public final MemberDefinition getLocalField() {
        return this.localField;
    }

    public final MemberDefinition getLocalField(Environment environment) {
        if (this.localField == null) {
            this.makeLocalField(environment);
        }
        return this.localField;
    }

    public final ClassDefinition getClient() {
        return this.client;
    }

    public final UplevelReference getNext() {
        return this.next;
    }

    public boolean isClientOuterField() {
        MemberDefinition memberDefinition = this.client.findOuterMember();
        return memberDefinition != null && this.localField == memberDefinition;
    }

    public boolean localArgumentAvailable(Environment environment, Context context) {
        MemberDefinition memberDefinition = context.field;
        if (memberDefinition.getClassDefinition() != this.client) {
            throw new CompilerError("localArgumentAvailable");
        }
        return memberDefinition.isConstructor() || memberDefinition.isVariable() || memberDefinition.isInitializer();
    }

    public void noteReference(Environment environment, Context context) {
        if (this.localField == null && !this.localArgumentAvailable(environment, context)) {
            this.makeLocalField(environment);
        }
    }

    private void makeLocalField(Environment environment) {
        this.client.referencesMustNotBeFrozen();
        int n = 524306;
        this.localField = environment.makeMemberDefinition(environment, this.localArgument.getWhere(), this.client, null, n, this.localArgument.getType(), this.localArgument.getName(), null, null, null);
    }

    public Expression makeLocalReference(Environment environment, Context context) {
        if (context.field.getClassDefinition() != this.client) {
            throw new CompilerError("makeLocalReference");
        }
        if (this.localArgumentAvailable(environment, context)) {
            return new IdentifierExpression(0L, this.localArgument);
        }
        return this.makeFieldReference(environment, context);
    }

    public Expression makeFieldReference(Environment environment, Context context) {
        Expression expression = context.findOuterLink(environment, 0L, this.localField);
        return new FieldExpression(0L, expression, this.localField);
    }

    public void willCodeArguments(Environment environment, Context context) {
        if (!this.isClientOuterField()) {
            context.noteReference(environment, this.target);
        }
        if (this.next != null) {
            this.next.willCodeArguments(environment, context);
        }
    }

    public void codeArguments(Environment environment, Context context, Assembler assembler, long l, MemberDefinition memberDefinition) {
        if (!this.isClientOuterField()) {
            Expression expression = context.makeReference(environment, this.target);
            expression.codeValue(environment, context, assembler);
        }
        if (this.next != null) {
            this.next.codeArguments(environment, context, assembler, l, memberDefinition);
        }
    }

    public void codeInitialization(Environment environment, Context context, Assembler assembler, long l, MemberDefinition memberDefinition) {
        if (this.localField != null && !this.isClientOuterField()) {
            Expression expression = context.makeReference(environment, this.target);
            Expression expression2 = this.makeFieldReference(environment, context);
            expression = new AssignExpression(expression.getWhere(), expression2, expression);
            expression.type = this.localField.getType();
            expression.code(environment, context, assembler);
        }
        if (this.next != null) {
            this.next.codeInitialization(environment, context, assembler, l, memberDefinition);
        }
    }

    public String toString() {
        return "[" + this.localArgument + " in " + this.client + "]";
    }
}

