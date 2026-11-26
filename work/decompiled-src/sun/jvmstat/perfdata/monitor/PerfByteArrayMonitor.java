/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor;

import java.nio.ByteBuffer;
import sun.jvmstat.monitor.AbstractMonitor;
import sun.jvmstat.monitor.ByteArrayMonitor;
import sun.jvmstat.monitor.Units;
import sun.jvmstat.monitor.Variability;

public class PerfByteArrayMonitor
extends AbstractMonitor
implements ByteArrayMonitor {
    ByteBuffer bb;

    public PerfByteArrayMonitor(String string, Units units, Variability variability, boolean bl, ByteBuffer byteBuffer, int n) {
        super(string, units, variability, bl, n);
        this.bb = byteBuffer;
    }

    @Override
    public Object getValue() {
        return this.byteArrayValue();
    }

    @Override
    public byte[] byteArrayValue() {
        this.bb.position(0);
        byte[] byArray = new byte[this.bb.limit()];
        this.bb.get(byArray);
        return byArray;
    }

    @Override
    public byte byteAt(int n) {
        this.bb.position(n);
        return this.bb.get();
    }

    public int getMaximumLength() {
        return this.bb.limit();
    }
}

