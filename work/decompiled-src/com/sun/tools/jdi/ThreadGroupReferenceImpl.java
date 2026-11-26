/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ThreadGroupReference;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.JDWP;
import com.sun.tools.jdi.JDWPException;
import com.sun.tools.jdi.ObjectReferenceImpl;
import com.sun.tools.jdi.VMListener;
import com.sun.tools.jdi.VirtualMachineImpl;
import java.util.Arrays;
import java.util.List;

public class ThreadGroupReferenceImpl
extends ObjectReferenceImpl
implements ThreadGroupReference,
VMListener {
    String name;
    ThreadGroupReference parent;
    boolean triedParent;

    @Override
    protected ObjectReferenceImpl.Cache newCache() {
        return new Cache();
    }

    ThreadGroupReferenceImpl(VirtualMachine virtualMachine, long l) {
        super(virtualMachine, l);
        this.vm.state().addListener(this);
    }

    @Override
    protected String description() {
        return "ThreadGroupReference " + this.uniqueID();
    }

    @Override
    public String name() {
        if (this.name == null) {
            try {
                this.name = JDWP.ThreadGroupReference.Name.process((VirtualMachineImpl)this.vm, (ThreadGroupReferenceImpl)this).groupName;
            } catch (JDWPException jDWPException) {
                throw jDWPException.toJDIException();
            }
        }
        return this.name;
    }

    @Override
    public ThreadGroupReference parent() {
        if (!this.triedParent) {
            try {
                this.parent = JDWP.ThreadGroupReference.Parent.process((VirtualMachineImpl)this.vm, (ThreadGroupReferenceImpl)this).parentGroup;
                this.triedParent = true;
            } catch (JDWPException jDWPException) {
                throw jDWPException.toJDIException();
            }
        }
        return this.parent;
    }

    @Override
    public void suspend() {
        for (ThreadReference objectReference : this.threads()) {
            objectReference.suspend();
        }
        for (ThreadGroupReference threadGroupReference : this.threadGroups()) {
            threadGroupReference.suspend();
        }
    }

    @Override
    public void resume() {
        for (ThreadReference objectReference : this.threads()) {
            objectReference.resume();
        }
        for (ThreadGroupReference threadGroupReference : this.threadGroups()) {
            threadGroupReference.resume();
        }
    }

    private JDWP.ThreadGroupReference.Children kids() {
        JDWP.ThreadGroupReference.Children children = null;
        try {
            Cache cache = (Cache)this.getCache();
            if (cache != null) {
                children = cache.kids;
            }
            if (children == null) {
                children = JDWP.ThreadGroupReference.Children.process(this.vm, this);
                if (cache != null) {
                    cache.kids = children;
                    if ((this.vm.traceFlags & 0x10) != 0) {
                        this.vm.printTrace(this.description() + " temporarily caching children ");
                    }
                }
            }
        } catch (JDWPException jDWPException) {
            throw jDWPException.toJDIException();
        }
        return children;
    }

    @Override
    public List<ThreadReference> threads() {
        return Arrays.asList((ThreadReference[])this.kids().childThreads);
    }

    @Override
    public List<ThreadGroupReference> threadGroups() {
        return Arrays.asList((ThreadGroupReference[])this.kids().childGroups);
    }

    @Override
    public String toString() {
        return "instance of " + this.referenceType().name() + "(name='" + this.name() + "', id=" + this.uniqueID() + ")";
    }

    @Override
    byte typeValueKey() {
        return 103;
    }

    private static class Cache
    extends ObjectReferenceImpl.Cache {
        JDWP.ThreadGroupReference.Children kids = null;

        private Cache() {
        }
    }
}

