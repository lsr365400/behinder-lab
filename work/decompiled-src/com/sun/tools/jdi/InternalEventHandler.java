/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ClassNotPreparedException;
import com.sun.jdi.InconsistentDebugInfoException;
import com.sun.jdi.ObjectCollectedException;
import com.sun.jdi.VMDisconnectedException;
import com.sun.jdi.VMOutOfMemoryException;
import com.sun.jdi.event.ClassPrepareEvent;
import com.sun.jdi.event.ClassUnloadEvent;
import com.sun.tools.jdi.EventQueueImpl;
import com.sun.tools.jdi.ReferenceTypeImpl;
import com.sun.tools.jdi.VirtualMachineImpl;

public class InternalEventHandler
implements Runnable {
    EventQueueImpl queue;
    VirtualMachineImpl vm;

    InternalEventHandler(VirtualMachineImpl virtualMachineImpl, EventQueueImpl eventQueueImpl) {
        this.vm = virtualMachineImpl;
        this.queue = eventQueueImpl;
        Thread thread2 = new Thread(virtualMachineImpl.threadGroupForJDI(), this, "JDI Internal Event Handler");
        thread2.setDaemon(true);
        thread2.start();
    }

    /*
     * Unable to fully structure code
     */
    @Override
    public void run() {
        if ((this.vm.traceFlags & 4) != 0) {
            this.vm.printTrace("Internal event handler running");
        }
        try {
            while (true) lbl-1000:
            // 5 sources

            {
                try {
                    block9: while (true) {
                        var1_1 = this.queue.removeInternal();
                        var2_8 = var1_1.eventIterator();
                        while (true) {
                            if (!var2_8.hasNext()) continue block9;
                            var3_9 = var2_8.nextEvent();
                            if (var3_9 instanceof ClassUnloadEvent) {
                                var4_10 = (ClassUnloadEvent)var3_9;
                                this.vm.removeReferenceType(var4_10.classSignature());
                                if ((this.vm.traceFlags & 4) == 0) continue;
                                this.vm.printTrace("Handled Unload Event for " + var4_10.classSignature());
                                continue;
                            }
                            if (!(var3_9 instanceof ClassPrepareEvent)) continue;
                            var4_10 = (ClassPrepareEvent)var3_9;
                            ((ReferenceTypeImpl)var4_10.referenceType()).markPrepared();
                            if ((this.vm.traceFlags & 4) == 0) continue;
                            this.vm.printTrace("Handled Prepare Event for " + var4_10.referenceType().name());
                        }
                        break;
                    }
                } catch (VMOutOfMemoryException var1_2) {
                    var1_2.printStackTrace();
                } catch (InconsistentDebugInfoException var1_3) {
                    var1_3.printStackTrace();
                } catch (ObjectCollectedException var1_4) {
                    var1_4.printStackTrace();
                } catch (ClassNotPreparedException var1_5) {
                    var1_5.printStackTrace();
                    continue;
                }
                break;
            }
        } catch (InterruptedException var1_6) {
        } catch (VMDisconnectedException var1_7) {
            // empty catch block
        }
        ** GOTO lbl-1000
        if ((this.vm.traceFlags & 4) != 0) {
            this.vm.printTrace("Internal event handler exiting");
        }
    }
}

