/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.constExpr;

import com.sun.tools.corba.se.idl.Util;
import com.sun.tools.corba.se.idl.constExpr.BinaryExpr;
import com.sun.tools.corba.se.idl.constExpr.EvaluationException;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import java.math.BigInteger;

public class ShiftLeft
extends BinaryExpr {
    protected ShiftLeft(Expression expression, Expression expression2) {
        super("<<", expression, expression2);
    }

    @Override
    public Object evaluate() throws EvaluationException {
        try {
            Number number = (Number)this.left().evaluate();
            Number number2 = (Number)this.right().evaluate();
            if (number instanceof Float || number instanceof Double || number2 instanceof Float || number2 instanceof Double) {
                String[] stringArray = new String[]{Util.getMessage("EvaluationException.left"), this.left().value().getClass().getName(), this.right().value().getClass().getName()};
                throw new EvaluationException(Util.getMessage("EvaluationException.1", stringArray));
            }
            BigInteger bigInteger = (BigInteger)this.coerceToTarget(number);
            BigInteger bigInteger2 = (BigInteger)number2;
            BigInteger bigInteger3 = bigInteger.shiftLeft(bigInteger2.intValue());
            if (this.type().indexOf("short") >= 0) {
                bigInteger3 = bigInteger3.mod(twoPow16);
            } else if (this.type().indexOf("long") >= 0) {
                bigInteger3 = bigInteger3.mod(twoPow32);
            } else if (this.type().indexOf("long long") >= 0) {
                bigInteger3 = bigInteger3.mod(twoPow64);
            }
            this.value(this.coerceToTarget(bigInteger3));
        } catch (ClassCastException classCastException) {
            String[] stringArray = new String[]{Util.getMessage("EvaluationException.left"), this.left().value().getClass().getName(), this.right().value().getClass().getName()};
            throw new EvaluationException(Util.getMessage("EvaluationException.1", stringArray));
        }
        return this.value();
    }
}

