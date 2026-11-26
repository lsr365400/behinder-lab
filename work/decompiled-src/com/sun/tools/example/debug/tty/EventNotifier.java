/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.example.debug.tty;

import com.sun.jdi.event.BreakpointEvent;
import com.sun.jdi.event.ClassPrepareEvent;
import com.sun.jdi.event.ClassUnloadEvent;
import com.sun.jdi.event.Event;
import com.sun.jdi.event.ExceptionEvent;
import com.sun.jdi.event.MethodEntryEvent;
import com.sun.jdi.event.MethodExitEvent;
import com.sun.jdi.event.StepEvent;
import com.sun.jdi.event.ThreadDeathEvent;
import com.sun.jdi.event.ThreadStartEvent;
import com.sun.jdi.event.VMDeathEvent;
import com.sun.jdi.event.VMDisconnectEvent;
import com.sun.jdi.event.VMStartEvent;
import com.sun.jdi.event.WatchpointEvent;

interface EventNotifier {
    public void vmStartEvent(VMStartEvent var1);

    public void vmDeathEvent(VMDeathEvent var1);

    public void vmDisconnectEvent(VMDisconnectEvent var1);

    public void threadStartEvent(ThreadStartEvent var1);

    public void threadDeathEvent(ThreadDeathEvent var1);

    public void classPrepareEvent(ClassPrepareEvent var1);

    public void classUnloadEvent(ClassUnloadEvent var1);

    public void breakpointEvent(BreakpointEvent var1);

    public void fieldWatchEvent(WatchpointEvent var1);

    public void stepEvent(StepEvent var1);

    public void exceptionEvent(ExceptionEvent var1);

    public void methodEntryEvent(MethodEntryEvent var1);

    public boolean methodExitEvent(MethodExitEvent var1);

    public void vmInterrupted();

    public void receivedEvent(Event var1);
}

