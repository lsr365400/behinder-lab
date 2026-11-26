/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.tree.Context;
import sun.tools.tree.Statement;
import sun.tools.tree.Vset;

public class CheckContext
extends Context {
    public Vset vsBreak = Vset.DEAD_END;
    public Vset vsContinue = Vset.DEAD_END;
    public Vset vsTryExit = Vset.DEAD_END;

    CheckContext(Context context, Statement statement) {
        super(context, statement);
    }
}

