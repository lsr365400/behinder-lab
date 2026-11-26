/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.monitor.remote;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RemoteVm
extends Remote {
    public byte[] getBytes() throws RemoteException;

    public int getCapacity() throws RemoteException;

    public int getLocalVmId() throws RemoteException;

    public void detach() throws RemoteException;
}

