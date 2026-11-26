/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.comp;

import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.comp.AttrContext;
import com.sun.tools.javac.comp.Env;
import com.sun.tools.javac.util.Context;
import java.util.Collection;
import java.util.HashMap;

class TypeEnvs {
    private static final long serialVersionUID = 571524752489954631L;
    protected static final Context.Key<TypeEnvs> typeEnvsKey = new Context.Key();
    private HashMap<Symbol.TypeSymbol, Env<AttrContext>> map = new HashMap();

    public static TypeEnvs instance(Context context) {
        TypeEnvs typeEnvs = context.get(typeEnvsKey);
        if (typeEnvs == null) {
            typeEnvs = new TypeEnvs(context);
        }
        return typeEnvs;
    }

    protected TypeEnvs(Context context) {
        context.put(typeEnvsKey, this);
    }

    Env<AttrContext> get(Symbol.TypeSymbol typeSymbol) {
        return this.map.get(typeSymbol);
    }

    Env<AttrContext> put(Symbol.TypeSymbol typeSymbol, Env<AttrContext> env) {
        return this.map.put(typeSymbol, env);
    }

    Env<AttrContext> remove(Symbol.TypeSymbol typeSymbol) {
        return this.map.remove(typeSymbol);
    }

    Collection<Env<AttrContext>> values() {
        return this.map.values();
    }

    void clear() {
        this.map.clear();
    }
}

