/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.asm;

import java.util.Enumeration;
import java.util.Hashtable;
import sun.tools.asm.Label;
import sun.tools.asm.SwitchDataEnumeration;

public final class SwitchData {
    int minValue;
    int maxValue;
    Label defaultLabel = new Label();
    Hashtable<Integer, Label> tab = new Hashtable();
    Hashtable<Integer, Long> whereCaseTab = null;

    public Label get(int n) {
        return this.tab.get(n);
    }

    public Label get(Integer n) {
        return this.tab.get(n);
    }

    public void add(int n, Label label) {
        if (this.tab.size() == 0) {
            this.minValue = n;
            this.maxValue = n;
        } else {
            if (n < this.minValue) {
                this.minValue = n;
            }
            if (n > this.maxValue) {
                this.maxValue = n;
            }
        }
        this.tab.put(n, label);
    }

    public Label getDefaultLabel() {
        return this.defaultLabel;
    }

    public synchronized Enumeration<Integer> sortedKeys() {
        return new SwitchDataEnumeration(this.tab);
    }

    public void initTableCase() {
        this.whereCaseTab = new Hashtable();
    }

    public void addTableCase(int n, long l) {
        if (this.whereCaseTab != null) {
            this.whereCaseTab.put(n, l);
        }
    }

    public void addTableDefault(long l) {
        if (this.whereCaseTab != null) {
            this.whereCaseTab.put((Integer)((Object)"default"), l);
        }
    }

    public long whereCase(Object object) {
        Long l = this.whereCaseTab.get(object);
        return l == null ? 0L : l;
    }

    public boolean getDefault() {
        return this.whereCase("default") != 0L;
    }
}

