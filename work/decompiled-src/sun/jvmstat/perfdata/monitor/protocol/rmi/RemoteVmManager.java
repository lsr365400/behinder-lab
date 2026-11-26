/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor.protocol.rmi;

import java.rmi.RemoteException;
import java.util.HashSet;
import java.util.Set;
import sun.jvmstat.monitor.MonitorException;
import sun.jvmstat.monitor.remote.RemoteHost;

public class RemoteVmManager {
    private RemoteHost remoteHost;
    private String user;

    public RemoteVmManager(RemoteHost remoteHost) {
        this(remoteHost, null);
    }

    public RemoteVmManager(RemoteHost remoteHost, String string) {
        this.user = string;
        this.remoteHost = remoteHost;
    }

    public Set<Integer> activeVms() throws MonitorException {
        int[] nArray = null;
        try {
            nArray = this.remoteHost.activeVms();
        } catch (RemoteException remoteException) {
            throw new MonitorException("Error communicating with remote host: " + remoteException.getMessage(), remoteException);
        }
        HashSet<Integer> hashSet = new HashSet<Integer>(nArray.length);
        for (int i = 0; i < nArray.length; ++i) {
            hashSet.add(new Integer(nArray[i]));
        }
        return hashSet;
    }
}

