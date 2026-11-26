/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Hashtable;
import sun.tools.java.ClassDeclaration;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.ThisExpression;
import sun.tools.tree.UnaryExpression;
import sun.tools.tree.Vset;

public class SuperExpression
extends ThisExpression {
    public SuperExpression(long l) {
        super(83, l);
    }

    public SuperExpression(long l, Expression expression) {
        super(l, expression);
        this.op = 83;
    }

    public SuperExpression(long l, Context context) {
        super(l, context);
        this.op = 83;
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        vset = this.checkCommon(environment, context, vset, hashtable);
        if (this.type != Type.tError) {
            environment.error(this.where, "undef.var.super", idSuper);
        }
        return vset;
    }

    @Override
    public Vset checkAmbigName(Environment environment, Context context, Vset vset, Hashtable hashtable, UnaryExpression unaryExpression) {
        return this.checkCommon(environment, context, vset, hashtable);
    }

    private Vset checkCommon(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        ClassDeclaration classDeclaration = context.field.getClassDefinition().getSuperClass();
        if (classDeclaration == null) {
            environment.error(this.where, "undef.var", idSuper);
            this.type = Type.tError;
            return vset;
        }
        vset = super.checkValue(environment, context, vset, hashtable);
        this.type = classDeclaration.getType();
        return vset;
    }
}

