/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor;

import java.util.List;
import sun.jvmstat.monitor.Monitor;
import sun.jvmstat.monitor.MonitorException;
import sun.jvmstat.monitor.VmIdentifier;
import sun.jvmstat.monitor.event.VmListener;
import sun.jvmstat.monitor.remote.BufferedMonitoredVm;
import sun.jvmstat.perfdata.monitor.AbstractPerfDataBuffer;
import sun.jvmstat.perfdata.monitor.MonitorStatus;

public abstract class AbstractMonitoredVm
implements BufferedMonitoredVm {
    protected VmIdentifier vmid;
    protected AbstractPerfDataBuffer pdb;
    protected int interval;

    public AbstractMonitoredVm(VmIdentifier vmIdentifier, int n) throws MonitorException {
        this.vmid = vmIdentifier;
        this.interval = n;
    }

    @Override
    public VmIdentifier getVmIdentifier() {
        return this.vmid;
    }

    @Override
    public Monitor findByName(String string) throws MonitorException {
        return this.pdb.findByName(string);
    }

    @Override
    public List<Monitor> findByPattern(String string) throws MonitorException {
        return this.pdb.findByPattern(string);
    }

    @Override
    public void detach() {
    }

    @Override
    public void setInterval(int n) {
        this.interval = n;
    }

    @Override
    public int getInterval() {
        return this.interval;
    }

    @Override
    public void setLastException(Exception exception) {
    }

    @Override
    public Exception getLastException() {
        return null;
    }

    @Override
    public void clearLastException() {
    }

    @Override
    public boolean isErrored() {
        return false;
    }

    public MonitorStatus getMonitorStatus() throws MonitorException {
        return this.pdb.getMonitorStatus();
    }

    @Override
    public abstract void addVmListener(VmListener var1);

    @Override
    public abstract void removeVmListener(VmListener var1);

    @Override
    public byte[] getBytes() {
        return this.pdb.getBytes();
    }

    @Override
    public int getCapacity() {
        return this.pdb.getCapacity();
    }
}

