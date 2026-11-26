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

public interface ExprFactory {
    public And and(Expression var1, Expression var2);

    public BooleanAnd booleanAnd(Expression var1, Expression var2);

    public BooleanNot booleanNot(Expression var1);

    public BooleanOr booleanOr(Expression var1, Expression var2);

    public Divide divide(Expression var1, Expression var2);

    public Equal equal(Expression var1, Expression var2);

    public GreaterEqual greaterEqual(Expression var1, Expression var2);

    public GreaterThan greaterThan(Expression var1, Expression var2);

    public LessEqual lessEqual(Expression var1, Expression var2);

    public LessThan lessThan(Expression var1, Expression var2);

    public Minus minus(Expression var1, Expression var2);

    public Modulo modulo(Expression var1, Expression var2);

    public Negative negative(Expression var1);

    public Not not(Expression var1);

    public NotEqual notEqual(Expression var1, Expression var2);

    public Or or(Expression var1, Expression var2);

    public Plus plus(Expression var1, Expression var2);

    public Positive positive(Expression var1);

    public ShiftLeft shiftLeft(Expression var1, Expression var2);

    public ShiftRight shiftRight(Expression var1, Expression var2);

    public Terminal terminal(String var1, Character var2, boolean var3);

    public Terminal terminal(String var1, Boolean var2);

    public Terminal terminal(String var1, Double var2);

    public Terminal terminal(String var1, BigInteger var2);

    public Terminal terminal(String var1, boolean var2);

    public Terminal terminal(ConstEntry var1);

    public Times times(Expression var1, Expression var2);

    public Xor xor(Expression var1, Expression var2);
}

