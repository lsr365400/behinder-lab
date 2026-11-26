/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Arguments;
import com.sun.tools.corba.se.idl.DefaultSymtabFactory;
import com.sun.tools.corba.se.idl.GenFactory;
import com.sun.tools.corba.se.idl.SymtabFactory;
import com.sun.tools.corba.se.idl.constExpr.DefaultExprFactory;
import com.sun.tools.corba.se.idl.constExpr.ExprFactory;

public class Factories {
    public GenFactory genFactory() {
        return null;
    }

    public SymtabFactory symtabFactory() {
        return new DefaultSymtabFactory();
    }

    public ExprFactory exprFactory() {
        return new DefaultExprFactory();
    }

    public Arguments arguments() {
        return new Arguments();
    }

    public String[] languageKeywords() {
        return null;
    }
}

