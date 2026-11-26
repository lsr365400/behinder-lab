/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor;

import java.nio.ByteBuffer;
import sun.jvmstat.monitor.Variability;
import sun.jvmstat.perfdata.monitor.PerfStringMonitor;

public class PerfStringVariableMonitor
extends PerfStringMonitor {
    public PerfStringVariableMonitor(String string, boolean bl, ByteBuffer byteBuffer) {
        this(string, bl, byteBuffer, byteBuffer.limit());
    }

    public PerfStringVariableMonitor(String string, boolean bl, ByteBuffer byteBuffer, int n) {
        super(string, Variability.VARIABLE, bl, byteBuffer, n + 1);
    }
}

