/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.constExpr;

import com.sun.tools.corba.se.idl.constExpr.Expression;

public abstract class UnaryExpr
extends Expression {
    private String _op = "";
    private Expression _operand = null;

    public UnaryExpr(String string, Expression expression) {
        this._op = string;
        this._operand = expression;
    }

    public void op(String string) {
        this._op = string == null ? "" : string;
    }

    public String op() {
        return this._op;
    }

    public void operand(Expression expression) {
        this._operand = expression;
    }

    public Expression operand() {
        return this._operand;
    }
}

