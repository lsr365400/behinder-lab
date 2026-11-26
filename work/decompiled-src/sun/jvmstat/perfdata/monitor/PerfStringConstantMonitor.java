/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor;

import java.nio.ByteBuffer;
import sun.jvmstat.monitor.Variability;
import sun.jvmstat.perfdata.monitor.PerfStringMonitor;

public class PerfStringConstantMonitor
extends PerfStringMonitor {
    String data = super.stringValue();

    public PerfStringConstantMonitor(String string, boolean bl, ByteBuffer byteBuffer) {
        super(string, Variability.CONSTANT, bl, byteBuffer);
    }

    @Override
    public Object getValue() {
        return this.data;
    }

    @Override
    public String stringValue() {
        return this.data;
    }
}

