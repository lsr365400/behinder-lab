/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.jstat;

import java.util.Comparator;
import sun.jvmstat.monitor.Monitor;

class DescendingMonitorComparator
implements Comparator<Monitor> {
    DescendingMonitorComparator() {
    }

    @Override
    public int compare(Monitor monitor2, Monitor monitor3) {
        String string = monitor2.getName();
        String string2 = monitor3.getName();
        return string2.compareTo(string);
    }
}

