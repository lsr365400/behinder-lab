/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.monitor;

import java.util.List;
import sun.jvmstat.monitor.Monitor;
import sun.jvmstat.monitor.MonitorException;
import sun.jvmstat.monitor.VmIdentifier;
import sun.jvmstat.monitor.event.VmListener;

public interface MonitoredVm {
    public VmIdentifier getVmIdentifier();

    public Monitor findByName(String var1) throws MonitorException;

    public List<Monitor> findByPattern(String var1) throws MonitorException;

    public void detach();

    public void setInterval(int var1);

    public int getInterval();

    public void setLastException(Exception var1);

    public Exception getLastException();

    public void clearLastException();

    public boolean isErrored();

    public void addVmListener(VmListener var1) throws MonitorException;

    public void removeVmListener(VmListener var1) throws MonitorException;
}

