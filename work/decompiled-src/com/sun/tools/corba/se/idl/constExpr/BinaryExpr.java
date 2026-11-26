/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.constExpr;

import com.sun.tools.corba.se.idl.constExpr.Expression;

public abstract class BinaryExpr
extends Expression {
    private String _op = "";
    private Expression _left = null;
    private Expression _right = null;

    public BinaryExpr(String string, Expression expression, Expression expression2) {
        this._op = string;
        this._left = expression;
        this._right = expression2;
    }

    public void op(String string) {
        this._op = string == null ? "" : string;
    }

    public String op() {
        return this._op;
    }

    public void left(Expression expression) {
        this._left = expression;
    }

    public Expression left() {
        return this._left;
    }

    public void right(Expression expression) {
        this._right = expression;
    }

    public Expression right() {
        return this._right;
    }
}

