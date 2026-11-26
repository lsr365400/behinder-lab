/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.constExpr;

import com.sun.tools.corba.se.idl.Util;
import com.sun.tools.corba.se.idl.constExpr.BinaryExpr;
import com.sun.tools.corba.se.idl.constExpr.EvaluationException;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import java.math.BigInteger;

public class Or
extends BinaryExpr {
    protected Or(Expression expression, Expression expression2) {
        super("|", expression, expression2);
    }

    @Override
    public Object evaluate() throws EvaluationException {
        try {
            Number number = (Number)this.left().evaluate();
            Number number2 = (Number)this.right().evaluate();
            if (number instanceof Float || number instanceof Double || number2 instanceof Float || number2 instanceof Double) {
                String[] stringArray = new String[]{Util.getMessage("EvaluationException.or"), this.left().value().getClass().getName(), this.right().value().getClass().getName()};
                throw new EvaluationException(Util.getMessage("EvaluationException.1", stringArray));
            }
            BigInteger bigInteger = this.toUnsigned((BigInteger)number);
            BigInteger bigInteger2 = this.toUnsigned((BigInteger)number2);
            this.value((BigInteger)this.coerceToTarget(bigInteger.or(bigInteger2)));
        } catch (ClassCastException classCastException) {
            String[] stringArray = new String[]{Util.getMessage("EvaluationException.or"), this.left().value().getClass().getName(), this.right().value().getClass().getName()};
            throw new EvaluationException(Util.getMessage("EvaluationException.1", stringArray));
        }
        return this.value();
    }
}

