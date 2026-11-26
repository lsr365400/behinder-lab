/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.asm;

import java.util.Vector;
import sun.tools.asm.CatchData;
import sun.tools.asm.Label;

public final class TryData {
    Vector<CatchData> catches = new Vector();
    Label endLabel = new Label();

    public CatchData add(Object object) {
        CatchData catchData = new CatchData(object);
        this.catches.addElement(catchData);
        return catchData;
    }

    public CatchData getCatch(int n) {
        return this.catches.elementAt(n);
    }

    public Label getEndLabel() {
        return this.endLabel;
    }
}

