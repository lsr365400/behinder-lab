/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.constExpr;

import com.sun.tools.corba.se.idl.Util;
import com.sun.tools.corba.se.idl.constExpr.EvaluationException;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import com.sun.tools.corba.se.idl.constExpr.UnaryExpr;
import java.math.BigInteger;

public class BooleanNot
extends UnaryExpr {
    protected BooleanNot(Expression expression) {
        super("!", expression);
    }

    @Override
    public Object evaluate() throws EvaluationException {
        try {
            Object object = this.operand().evaluate();
            Boolean bl = object instanceof Number ? (object instanceof BigInteger ? new Boolean(((BigInteger)object).compareTo(zero) != 0) : new Boolean(((Number)object).longValue() != 0L)) : (Boolean)object;
            this.value(new Boolean(bl == false));
        } catch (ClassCastException classCastException) {
            String[] stringArray = new String[]{Util.getMessage("EvaluationException.booleanNot"), this.operand().value().getClass().getName()};
            throw new EvaluationException(Util.getMessage("EvaluationException.2", stringArray));
        }
        return this.value();
    }
}

