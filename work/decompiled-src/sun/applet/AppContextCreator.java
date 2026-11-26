/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import sun.awt.AppContext;
import sun.awt.SunToolkit;

class AppContextCreator
extends Thread {
    Object syncObject = new Object();
    AppContext appContext = null;
    volatile boolean created = false;

    AppContextCreator(ThreadGroup threadGroup) {
        super(threadGroup, "AppContextCreator");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void run() {
        this.appContext = SunToolkit.createNewAppContext();
        this.created = true;
        Object object = this.syncObject;
        synchronized (object) {
            this.syncObject.notifyAll();
        }
    }
}

