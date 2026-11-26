/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.constExpr;

import com.sun.tools.corba.se.idl.ConstEntry;
import com.sun.tools.corba.se.idl.constExpr.And;
import com.sun.tools.corba.se.idl.constExpr.BooleanAnd;
import com.sun.tools.corba.se.idl.constExpr.BooleanNot;
import com.sun.tools.corba.se.idl.constExpr.BooleanOr;
import com.sun.tools.corba.se.idl.constExpr.Divide;
import com.sun.tools.corba.se.idl.constExpr.Equal;
import com.sun.tools.corba.se.idl.constExpr.ExprFactory;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import com.sun.tools.corba.se.idl.constExpr.GreaterEqual;
import com.sun.tools.corba.se.idl.constExpr.GreaterThan;
import com.sun.tools.corba.se.idl.constExpr.LessEqual;
import com.sun.tools.corba.se.idl.constExpr.LessThan;
import com.sun.tools.corba.se.idl.constExpr.Minus;
import com.sun.tools.corba.se.idl.constExpr.Modulo;
import com.sun.tools.corba.se.idl.constExpr.Negative;
import com.sun.tools.corba.se.idl.constExpr.Not;
import com.sun.tools.corba.se.idl.constExpr.NotEqual;
import com.sun.tools.corba.se.idl.constExpr.Or;
import com.sun.tools.corba.se.idl.constExpr.Plus;
import com.sun.tools.corba.se.idl.constExpr.Positive;
import com.sun.tools.corba.se.idl.constExpr.ShiftLeft;
import com.sun.tools.corba.se.idl.constExpr.ShiftRight;
import com.sun.tools.corba.se.idl.constExpr.Terminal;
import com.sun.tools.corba.se.idl.constExpr.Times;
import com.sun.tools.corba.se.idl.constExpr.Xor;
import java.math.BigInteger;

public class DefaultExprFactory
implements ExprFactory {
    @Override
    public And and(Expression expression, Expression expression2) {
        return new And(expression, expression2);
    }

    @Override
    public BooleanAnd booleanAnd(Expression expression, Expression expression2) {
        return new BooleanAnd(expression, expression2);
    }

    @Override
    public BooleanNot booleanNot(Expression expression) {
        return new BooleanNot(expression);
    }

    @Override
    public BooleanOr booleanOr(Expression expression, Expression expression2) {
        return new BooleanOr(expression, expression2);
    }

    @Override
    public Divide divide(Expression expression, Expression expression2) {
        return new Divide(expression, expression2);
    }

    @Override
    public Equal equal(Expression expression, Expression expression2) {
        return new Equal(expression, expression2);
    }

    @Override
    public GreaterEqual greaterEqual(Expression expression, Expression expression2) {
        return new GreaterEqual(expression, expression2);
    }

    @Override
    public GreaterThan greaterThan(Expression expression, Expression expression2) {
        return new GreaterThan(expression, expression2);
    }

    @Override
    public LessEqual lessEqual(Expression expression, Expression expression2) {
        return new LessEqual(expression, expression2);
    }

    @Override
    public LessThan lessThan(Expression expression, Expression expression2) {
        return new LessThan(expression, expression2);
    }

    @Override
    public Minus minus(Expression expression, Expression expression2) {
        return new Minus(expression, expression2);
    }

    @Override
    public Modulo modulo(Expression expression, Expression expression2) {
        return new Modulo(expression, expression2);
    }

    @Override
    public Negative negative(Expression expression) {
        return new Negative(expression);
    }

    @Override
    public Not not(Expression expression) {
        return new Not(expression);
    }

    @Override
    public NotEqual notEqual(Expression expression, Expression expression2) {
        return new NotEqual(expression, expression2);
    }

    @Override
    public Or or(Expression expression, Expression expression2) {
        return new Or(expression, expression2);
    }

    @Override
    public Plus plus(Expression expression, Expression expression2) {
        return new Plus(expression, expression2);
    }

    @Override
    public Positive positive(Expression expression) {
        return new Positive(expression);
    }

    @Override
    public ShiftLeft shiftLeft(Expression expression, Expression expression2) {
        return new ShiftLeft(expression, expression2);
    }

    @Override
    public ShiftRight shiftRight(Expression expression, Expression expression2) {
        return new ShiftRight(expression, expression2);
    }

    @Override
    public Terminal terminal(String string, Character c, boolean bl) {
        return new Terminal(string, c, bl);
    }

    @Override
    public Terminal terminal(String string, Boolean bl) {
        return new Terminal(string, bl);
    }

    @Override
    public Terminal terminal(String string, BigInteger bigInteger) {
        return new Terminal(string, bigInteger);
    }

    @Override
    public Terminal terminal(String string, Double d) {
        return new Terminal(string, d);
    }

    @Override
    public Terminal terminal(String string, boolean bl) {
        return new Terminal(string, bl);
    }

    @Override
    public Terminal terminal(ConstEntry constEntry) {
        return new Terminal(constEntry);
    }

    @Override
    public Times times(Expression expression, Expression expression2) {
        return new Times(expression, expression2);
    }

    @Override
    public Xor xor(Expression expression, Expression expression2) {
        return new Xor(expression, expression2);
    }
}

