/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JBlock;
import com.sun.codemodel.internal.JCatchBlock;
import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JStatement;
import java.util.ArrayList;
import java.util.List;

public class JTryBlock
implements JStatement {
    private JBlock body = new JBlock();
    private List<JCatchBlock> catches = new ArrayList<JCatchBlock>();
    private JBlock _finally = null;

    JTryBlock() {
    }

    public JBlock body() {
        return this.body;
    }

    public JCatchBlock _catch(JClass exception) {
        JCatchBlock cb = new JCatchBlock(exception);
        this.catches.add(cb);
        return cb;
    }

    public JBlock _finally() {
        if (this._finally == null) {
            this._finally = new JBlock();
        }
        return this._finally;
    }

    @Override
    public void state(JFormatter f) {
        f.p("try").g(this.body);
        for (JCatchBlock cb : this.catches) {
            f.g(cb);
        }
        if (this._finally != null) {
            f.p("finally").g(this._finally);
        }
        f.nl();
    }
}

