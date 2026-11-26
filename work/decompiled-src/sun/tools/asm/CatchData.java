/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.asm;

import sun.tools.asm.Label;

public final class CatchData {
    Object type;
    Label label;

    CatchData(Object object) {
        this.type = object;
        this.label = new Label();
    }

    public Label getLabel() {
        return this.label;
    }

    public Object getType() {
        return this.type;
    }
}

