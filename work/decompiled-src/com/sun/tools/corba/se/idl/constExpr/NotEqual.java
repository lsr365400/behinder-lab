/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.constExpr;

import com.sun.tools.corba.se.idl.Util;
import com.sun.tools.corba.se.idl.constExpr.BinaryExpr;
import com.sun.tools.corba.se.idl.constExpr.EvaluationException;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import java.math.BigInteger;

public class NotEqual
extends BinaryExpr {
    protected NotEqual(Expression expression, Expression expression2) {
        super("!=", expression, expression2);
    }

    @Override
    public Object evaluate() throws EvaluationException {
        try {
            Object object = this.left().evaluate();
            if (object instanceof Boolean) {
                Boolean bl = (Boolean)object;
                Boolean bl2 = (Boolean)this.right().evaluate();
                this.value(new Boolean(bl.booleanValue() != bl2.booleanValue()));
            } else {
                Number number = (Number)object;
                Number number2 = (Number)this.right().evaluate();
                if (number instanceof Float || number instanceof Double || number2 instanceof Float || number2 instanceof Double) {
                    this.value(new Boolean(number.doubleValue() != number2.doubleValue()));
                } else {
                    this.value(new Boolean(!((BigInteger)number).equals((BigInteger)number2)));
                }
            }
        } catch (ClassCastException classCastException) {
            String[] stringArray = new String[]{Util.getMessage("EvaluationException.notEqual"), this.left().value().getClass().getName(), this.right().value().getClass().getName()};
            throw new EvaluationException(Util.getMessage("EvaluationException.1", stringArray));
        }
        return this.value();
    }
}

