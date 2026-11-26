/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.constExpr;

import com.sun.tools.corba.se.idl.ConstEntry;
import com.sun.tools.corba.se.idl.constExpr.EvaluationException;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import java.math.BigInteger;

public class Terminal
extends Expression {
    protected Terminal(String string, Character c, boolean bl) {
        this.rep(string);
        this.value(c);
        if (bl) {
            this.type("wchar");
        } else {
            this.type("char");
        }
    }

    protected Terminal(String string, Boolean bl) {
        this.rep(string);
        this.value(bl);
    }

    protected Terminal(String string, BigInteger bigInteger) {
        this.rep(string);
        this.value(bigInteger);
    }

    protected Terminal(String string, Long l) {
        long l2 = l;
        this.rep(string);
        if (l2 > Integer.MAX_VALUE || l2 < Integer.MIN_VALUE) {
            this.value(l);
        } else {
            this.value(new Integer(l.intValue()));
        }
    }

    protected Terminal(String string, Double d) {
        this.rep(string);
        this.value(d);
    }

    protected Terminal(String string, boolean bl) {
        this.rep(string);
        this.value(string);
        if (bl) {
            this.type("wstring");
        } else {
            this.type("string");
        }
    }

    protected Terminal(ConstEntry constEntry) {
        this.rep(constEntry.fullName());
        this.value(constEntry);
    }

    @Override
    public Object evaluate() throws EvaluationException {
        if (this.value() instanceof ConstEntry) {
            return ((ConstEntry)this.value()).value().evaluate();
        }
        return this.value();
    }
}

