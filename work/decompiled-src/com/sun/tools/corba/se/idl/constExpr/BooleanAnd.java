/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.constExpr;

import com.sun.tools.corba.se.idl.Util;
import com.sun.tools.corba.se.idl.constExpr.BinaryExpr;
import com.sun.tools.corba.se.idl.constExpr.EvaluationException;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import java.math.BigInteger;

public class BooleanAnd
extends BinaryExpr {
    protected BooleanAnd(Expression expression, Expression expression2) {
        super("&&", expression, expression2);
    }

    @Override
    public Object evaluate() throws EvaluationException {
        try {
            Object object = this.left().evaluate();
            Object object2 = this.right().evaluate();
            Boolean bl = object instanceof Number ? (object instanceof BigInteger ? new Boolean(((BigInteger)object).compareTo(BigInteger.valueOf(0L)) != 0) : new Boolean(((Number)object).longValue() != 0L)) : (Boolean)object;
            Boolean bl2 = object2 instanceof Number ? (object2 instanceof BigInteger ? new Boolean(((BigInteger)object2).compareTo(zero) != 0) : new Boolean(((Number)object2).longValue() != 0L)) : (Boolean)object2;
            this.value(new Boolean(bl != false && bl2 != false));
        } catch (ClassCastException classCastException) {
            String[] stringArray = new String[]{Util.getMessage("EvaluationException.booleanAnd"), this.left().value().getClass().getName(), this.right().value().getClass().getName()};
            throw new EvaluationException(Util.getMessage("EvaluationException.1", stringArray));
        }
        return this.value();
    }
}

