/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor;

import java.nio.IntBuffer;
import sun.jvmstat.monitor.AbstractMonitor;
import sun.jvmstat.monitor.IntegerMonitor;
import sun.jvmstat.monitor.Units;
import sun.jvmstat.monitor.Variability;

public class PerfIntegerMonitor
extends AbstractMonitor
implements IntegerMonitor {
    IntBuffer ib;

    public PerfIntegerMonitor(String string, Units units, Variability variability, boolean bl, IntBuffer intBuffer) {
        super(string, units, variability, bl);
        this.ib = intBuffer;
    }

    @Override
    public Object getValue() {
        return new Integer(this.ib.get(0));
    }

    @Override
    public int intValue() {
        return this.ib.get(0);
    }
}

