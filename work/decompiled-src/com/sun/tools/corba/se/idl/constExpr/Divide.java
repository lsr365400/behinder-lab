/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.constExpr;

import com.sun.tools.corba.se.idl.Util;
import com.sun.tools.corba.se.idl.constExpr.BinaryExpr;
import com.sun.tools.corba.se.idl.constExpr.EvaluationException;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import java.math.BigInteger;

public class Divide
extends BinaryExpr {
    protected Divide(Expression expression, Expression expression2) {
        super("/", expression, expression2);
    }

    @Override
    public Object evaluate() throws EvaluationException {
        try {
            boolean bl;
            Number number = (Number)this.left().evaluate();
            Number number2 = (Number)this.right().evaluate();
            boolean bl2 = number instanceof Float || number instanceof Double;
            boolean bl3 = bl = number2 instanceof Float || number2 instanceof Double;
            if (bl2 && bl) {
                this.value(new Double(number.doubleValue() / number2.doubleValue()));
            } else {
                if (bl2 || bl) {
                    String[] stringArray = new String[]{Util.getMessage("EvaluationException.divide"), this.left().value().getClass().getName(), this.right().value().getClass().getName()};
                    throw new EvaluationException(Util.getMessage("EvaluationException.1", stringArray));
                }
                BigInteger bigInteger = (BigInteger)number;
                BigInteger bigInteger2 = (BigInteger)number2;
                this.value(bigInteger.divide(bigInteger2));
            }
        } catch (ClassCastException classCastException) {
            String[] stringArray = new String[]{Util.getMessage("EvaluationException.divide"), this.left().value().getClass().getName(), this.right().value().getClass().getName()};
            throw new EvaluationException(Util.getMessage("EvaluationException.1", stringArray));
        }
        return this.value();
    }
}

