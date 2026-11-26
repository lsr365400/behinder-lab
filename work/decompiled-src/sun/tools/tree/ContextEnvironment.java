/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.tree.Context;

final class ContextEnvironment
extends Environment {
    Context ctx;
    Environment innerEnv;

    ContextEnvironment(Environment environment, Context context) {
        super(environment, environment.getSource());
        this.ctx = context;
        this.innerEnv = environment;
    }

    @Override
    public Identifier resolveName(Identifier identifier) {
        return this.ctx.resolveName(this.innerEnv, identifier);
    }
}

