/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

import java.util.Comparator;

class StringComparator
implements Comparator {
    StringComparator() {
    }

    public int compare(Object object, Object object2) {
        String string = (String)object;
        String string2 = (String)object2;
        return string.compareTo(string2);
    }
}

