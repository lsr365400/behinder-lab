/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor;

import java.nio.LongBuffer;
import sun.jvmstat.monitor.AbstractMonitor;
import sun.jvmstat.monitor.LongMonitor;
import sun.jvmstat.monitor.Units;
import sun.jvmstat.monitor.Variability;

public class PerfLongMonitor
extends AbstractMonitor
implements LongMonitor {
    LongBuffer lb;

    public PerfLongMonitor(String string, Units units, Variability variability, boolean bl, LongBuffer longBuffer) {
        super(string, units, variability, bl);
        this.lb = longBuffer;
    }

    @Override
    public Object getValue() {
        return new Long(this.lb.get(0));
    }

    @Override
    public long longValue() {
        return this.lb.get(0);
    }
}

