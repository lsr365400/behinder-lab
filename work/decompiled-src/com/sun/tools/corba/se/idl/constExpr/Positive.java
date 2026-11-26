/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.constExpr;

import com.sun.tools.corba.se.idl.Util;
import com.sun.tools.corba.se.idl.constExpr.EvaluationException;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import com.sun.tools.corba.se.idl.constExpr.UnaryExpr;
import java.math.BigInteger;

public class Positive
extends UnaryExpr {
    protected Positive(Expression expression) {
        super("+", expression);
    }

    @Override
    public Object evaluate() throws EvaluationException {
        try {
            Number number = (Number)this.operand().evaluate();
            if (number instanceof Float || number instanceof Double) {
                this.value(new Double(number.doubleValue()));
            } else {
                this.value(((BigInteger)number).multiply(BigInteger.valueOf(((BigInteger)number).signum())));
            }
        } catch (ClassCastException classCastException) {
            String[] stringArray = new String[]{Util.getMessage("EvaluationException.pos"), this.operand().value().getClass().getName()};
            throw new EvaluationException(Util.getMessage("EvaluationException.2", stringArray));
        }
        return this.value();
    }
}

