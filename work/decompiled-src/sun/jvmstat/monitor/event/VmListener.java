/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.monitor.event;

import java.util.EventListener;
import sun.jvmstat.monitor.event.MonitorStatusChangeEvent;
import sun.jvmstat.monitor.event.VmEvent;

public interface VmListener
extends EventListener {
    public void monitorStatusChanged(MonitorStatusChangeEvent var1);

    public void monitorsUpdated(VmEvent var1);

    public void disconnected(VmEvent var1);
}

