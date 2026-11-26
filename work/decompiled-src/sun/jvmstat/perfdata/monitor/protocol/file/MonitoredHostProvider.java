/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor.protocol.file;

import java.util.HashSet;
import java.util.Set;
import sun.jvmstat.monitor.HostIdentifier;
import sun.jvmstat.monitor.MonitorException;
import sun.jvmstat.monitor.MonitoredHost;
import sun.jvmstat.monitor.MonitoredVm;
import sun.jvmstat.monitor.VmIdentifier;
import sun.jvmstat.monitor.event.HostListener;
import sun.jvmstat.perfdata.monitor.protocol.file.FileMonitoredVm;

public class MonitoredHostProvider
extends MonitoredHost {
    public static final int DEFAULT_POLLING_INTERVAL = 0;

    public MonitoredHostProvider(HostIdentifier hostIdentifier) {
        this.hostId = hostIdentifier;
    }

    @Override
    public MonitoredVm getMonitoredVm(VmIdentifier vmIdentifier) throws MonitorException {
        return this.getMonitoredVm(vmIdentifier, 0);
    }

    @Override
    public MonitoredVm getMonitoredVm(VmIdentifier vmIdentifier, int n) throws MonitorException {
        return new FileMonitoredVm(vmIdentifier, n);
    }

    @Override
    public void detach(MonitoredVm monitoredVm) {
        monitoredVm.detach();
    }

    @Override
    public void addHostListener(HostListener hostListener) {
    }

    @Override
    public void removeHostListener(HostListener hostListener) {
    }

    @Override
    public Set<Integer> activeVms() {
        return new HashSet<Integer>(0);
    }
}

