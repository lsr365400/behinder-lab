/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.asm;

import java.util.Arrays;
import java.util.Enumeration;
import java.util.Hashtable;
import sun.tools.asm.Label;

class SwitchDataEnumeration
implements Enumeration<Integer> {
    private Integer[] table;
    private int current_index = 0;

    SwitchDataEnumeration(Hashtable<Integer, Label> hashtable) {
        this.table = new Integer[hashtable.size()];
        int n = 0;
        Enumeration<Integer> enumeration = hashtable.keys();
        while (enumeration.hasMoreElements()) {
            this.table[n++] = enumeration.nextElement();
        }
        Arrays.sort((Object[])this.table);
        this.current_index = 0;
    }

    @Override
    public boolean hasMoreElements() {
        return this.current_index < this.table.length;
    }

    @Override
    public Integer nextElement() {
        return this.table[this.current_index++];
    }
}

