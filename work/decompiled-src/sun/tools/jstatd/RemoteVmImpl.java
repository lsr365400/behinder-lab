/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.jstatd;

import sun.jvmstat.monitor.remote.BufferedMonitoredVm;
import sun.jvmstat.monitor.remote.RemoteVm;

public class RemoteVmImpl
implements RemoteVm {
    private BufferedMonitoredVm mvm;

    RemoteVmImpl(BufferedMonitoredVm bufferedMonitoredVm) {
        this.mvm = bufferedMonitoredVm;
    }

    @Override
    public byte[] getBytes() {
        return this.mvm.getBytes();
    }

    @Override
    public int getCapacity() {
        return this.mvm.getCapacity();
    }

    @Override
    public void detach() {
        this.mvm.detach();
    }

    @Override
    public int getLocalVmId() {
        return this.mvm.getVmIdentifier().getLocalVmId();
    }
}

