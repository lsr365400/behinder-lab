/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.monitor.event;

import java.util.EventObject;
import sun.jvmstat.monitor.MonitoredVm;

public class VmEvent
extends EventObject {
    public VmEvent(MonitoredVm monitoredVm) {
        super(monitoredVm);
    }

    public MonitoredVm getMonitoredVm() {
        return (MonitoredVm)this.source;
    }
}

