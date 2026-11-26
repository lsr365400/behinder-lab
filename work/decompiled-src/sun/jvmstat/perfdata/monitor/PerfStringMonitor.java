/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import sun.jvmstat.monitor.StringMonitor;
import sun.jvmstat.monitor.Units;
import sun.jvmstat.monitor.Variability;
import sun.jvmstat.perfdata.monitor.PerfByteArrayMonitor;

public class PerfStringMonitor
extends PerfByteArrayMonitor
implements StringMonitor {
    private static Charset defaultCharset = Charset.defaultCharset();

    public PerfStringMonitor(String string, Variability variability, boolean bl, ByteBuffer byteBuffer) {
        this(string, variability, bl, byteBuffer, byteBuffer.limit());
    }

    public PerfStringMonitor(String string, Variability variability, boolean bl, ByteBuffer byteBuffer, int n) {
        super(string, Units.STRING, variability, bl, byteBuffer, n);
    }

    @Override
    public Object getValue() {
        return this.stringValue();
    }

    @Override
    public String stringValue() {
        int n;
        String string = "";
        byte[] byArray = this.byteArrayValue();
        if (byArray == null || byArray.length <= 1 || byArray[0] == 0) {
            return string;
        }
        for (n = 0; n < byArray.length && byArray[n] != 0; ++n) {
        }
        return new String(byArray, 0, n, defaultCharset);
    }
}

