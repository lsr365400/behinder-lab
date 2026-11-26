/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.monitor;

import sun.jvmstat.monitor.Monitor;

public interface ByteArrayMonitor
extends Monitor {
    public byte[] byteArrayValue();

    public byte byteAt(int var1);
}

