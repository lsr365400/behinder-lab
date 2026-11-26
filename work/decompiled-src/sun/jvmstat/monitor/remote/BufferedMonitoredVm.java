/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.monitor.remote;

import sun.jvmstat.monitor.MonitoredVm;

public interface BufferedMonitoredVm
extends MonitoredVm {
    public byte[] getBytes();

    public int getCapacity();
}

