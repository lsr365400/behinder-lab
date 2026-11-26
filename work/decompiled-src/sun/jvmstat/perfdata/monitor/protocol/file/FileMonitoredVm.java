/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor.protocol.file;

import sun.jvmstat.monitor.MonitorException;
import sun.jvmstat.monitor.VmIdentifier;
import sun.jvmstat.monitor.event.VmListener;
import sun.jvmstat.perfdata.monitor.AbstractMonitoredVm;
import sun.jvmstat.perfdata.monitor.protocol.file.PerfDataBuffer;

public class FileMonitoredVm
extends AbstractMonitoredVm {
    public FileMonitoredVm(VmIdentifier vmIdentifier, int n) throws MonitorException {
        super(vmIdentifier, n);
        this.pdb = new PerfDataBuffer(vmIdentifier);
    }

    @Override
    public void addVmListener(VmListener vmListener) {
    }

    @Override
    public void removeVmListener(VmListener vmListener) {
    }
}

