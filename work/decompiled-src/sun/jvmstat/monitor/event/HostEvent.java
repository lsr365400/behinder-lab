/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.monitor.event;

import java.util.EventObject;
import sun.jvmstat.monitor.MonitoredHost;

public class HostEvent
extends EventObject {
    public HostEvent(MonitoredHost monitoredHost) {
        super(monitoredHost);
    }

    public MonitoredHost getMonitoredHost() {
        return (MonitoredHost)this.source;
    }
}

