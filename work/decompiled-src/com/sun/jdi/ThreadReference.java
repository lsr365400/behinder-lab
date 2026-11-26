/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.IncompatibleThreadStateException;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.MonitorInfo;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.StackFrame;
import com.sun.jdi.ThreadGroupReference;
import com.sun.jdi.Value;
import java.util.List;
import jdk.Exported;

@Exported
public interface ThreadReference
extends ObjectReference {
    public static final int THREAD_STATUS_UNKNOWN = -1;
    public static final int THREAD_STATUS_ZOMBIE = 0;
    public static final int THREAD_STATUS_RUNNING = 1;
    public static final int THREAD_STATUS_SLEEPING = 2;
    public static final int THREAD_STATUS_MONITOR = 3;
    public static final int THREAD_STATUS_WAIT = 4;
    public static final int THREAD_STATUS_NOT_STARTED = 5;

    public String name();

    public void suspend();

    public void resume();

    public int suspendCount();

    public void stop(ObjectReference var1) throws InvalidTypeException;

    public void interrupt();

    public int status();

    public boolean isSuspended();

    public boolean isAtBreakpoint();

    public ThreadGroupReference threadGroup();

    public int frameCount() throws IncompatibleThreadStateException;

    public List<StackFrame> frames() throws IncompatibleThreadStateException;

    public StackFrame frame(int var1) throws IncompatibleThreadStateException;

    public List<StackFrame> frames(int var1, int var2) throws IncompatibleThreadStateException;

    public List<ObjectReference> ownedMonitors() throws IncompatibleThreadStateException;

    public List<MonitorInfo> ownedMonitorsAndFrames() throws IncompatibleThreadStateException;

    public ObjectReference currentContendedMonitor() throws IncompatibleThreadStateException;

    public void popFrames(StackFrame var1) throws IncompatibleThreadStateException;

    public void forceEarlyReturn(Value var1) throws InvalidTypeException, ClassNotLoadedException, IncompatibleThreadStateException;
}

