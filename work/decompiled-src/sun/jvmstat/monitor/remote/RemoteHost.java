/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.monitor.remote;

import java.rmi.Remote;
import java.rmi.RemoteException;
import sun.jvmstat.monitor.MonitorException;
import sun.jvmstat.monitor.remote.RemoteVm;

public interface RemoteHost
extends Remote {
    public RemoteVm attachVm(int var1, String var2) throws RemoteException, MonitorException;

    public void detachVm(RemoteVm var1) throws RemoteException, MonitorException;

    public int[] activeVms() throws RemoteException, MonitorException;
}

