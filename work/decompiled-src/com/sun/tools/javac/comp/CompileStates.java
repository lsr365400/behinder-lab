/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.comp;

import com.sun.tools.javac.comp.AttrContext;
import com.sun.tools.javac.comp.Env;
import com.sun.tools.javac.util.Context;
import java.util.HashMap;

public class CompileStates
extends HashMap<Env<AttrContext>, CompileState> {
    protected static final Context.Key<CompileStates> compileStatesKey = new Context.Key();
    private static final long serialVersionUID = 1812267524140424433L;
    protected Context context;

    public static CompileStates instance(Context context) {
        CompileStates compileStates = context.get(compileStatesKey);
        if (compileStates == null) {
            compileStates = new CompileStates(context);
        }
        return compileStates;
    }

    public CompileStates(Context context) {
        this.context = context;
        context.put(compileStatesKey, this);
    }

    public boolean isDone(Env<AttrContext> env, CompileState compileState) {
        CompileState compileState2 = (CompileState)((Object)this.get(env));
        return compileState2 != null && !compileState.isAfter(compileState2);
    }

    public static enum CompileState {
        INIT(0),
        PARSE(1),
        ENTER(2),
        PROCESS(3),
        ATTR(4),
        FLOW(5),
        TRANSTYPES(6),
        UNLAMBDA(7),
        LOWER(8),
        GENERATE(9);

        private final int value;

        private CompileState(int n2) {
            this.value = n2;
        }

        public boolean isAfter(CompileState compileState) {
            return this.value > compileState.value;
        }

        public static CompileState max(CompileState compileState, CompileState compileState2) {
            return compileState.value > compileState2.value ? compileState : compileState2;
        }
    }
}

