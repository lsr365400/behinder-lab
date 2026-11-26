/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.monitor.event;

import java.util.EventListener;
import sun.jvmstat.monitor.event.HostEvent;
import sun.jvmstat.monitor.event.VmStatusChangeEvent;

public interface HostListener
extends EventListener {
    public void vmStatusChanged(VmStatusChangeEvent var1);

    public void disconnected(HostEvent var1);
}

