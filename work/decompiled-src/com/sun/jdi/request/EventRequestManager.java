/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.request;

import com.sun.jdi.Field;
import com.sun.jdi.Location;
import com.sun.jdi.Mirror;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.request.AccessWatchpointRequest;
import com.sun.jdi.request.BreakpointRequest;
import com.sun.jdi.request.ClassPrepareRequest;
import com.sun.jdi.request.ClassUnloadRequest;
import com.sun.jdi.request.EventRequest;
import com.sun.jdi.request.ExceptionRequest;
import com.sun.jdi.request.MethodEntryRequest;
import com.sun.jdi.request.MethodExitRequest;
import com.sun.jdi.request.ModificationWatchpointRequest;
import com.sun.jdi.request.MonitorContendedEnterRequest;
import com.sun.jdi.request.MonitorContendedEnteredRequest;
import com.sun.jdi.request.MonitorWaitRequest;
import com.sun.jdi.request.MonitorWaitedRequest;
import com.sun.jdi.request.StepRequest;
import com.sun.jdi.request.ThreadDeathRequest;
import com.sun.jdi.request.ThreadStartRequest;
import com.sun.jdi.request.VMDeathRequest;
import java.util.List;
import jdk.Exported;

@Exported
public interface EventRequestManager
extends Mirror {
    public ClassPrepareRequest createClassPrepareRequest();

    public ClassUnloadRequest createClassUnloadRequest();

    public ThreadStartRequest createThreadStartRequest();

    public ThreadDeathRequest createThreadDeathRequest();

    public ExceptionRequest createExceptionRequest(ReferenceType var1, boolean var2, boolean var3);

    public MethodEntryRequest createMethodEntryRequest();

    public MethodExitRequest createMethodExitRequest();

    public MonitorContendedEnterRequest createMonitorContendedEnterRequest();

    public MonitorContendedEnteredRequest createMonitorContendedEnteredRequest();

    public MonitorWaitRequest createMonitorWaitRequest();

    public MonitorWaitedRequest createMonitorWaitedRequest();

    public StepRequest createStepRequest(ThreadReference var1, int var2, int var3);

    public BreakpointRequest createBreakpointRequest(Location var1);

    public AccessWatchpointRequest createAccessWatchpointRequest(Field var1);

    public ModificationWatchpointRequest createModificationWatchpointRequest(Field var1);

    public VMDeathRequest createVMDeathRequest();

    public void deleteEventRequest(EventRequest var1);

    public void deleteEventRequests(List<? extends EventRequest> var1);

    public void deleteAllBreakpoints();

    public List<StepRequest> stepRequests();

    public List<ClassPrepareRequest> classPrepareRequests();

    public List<ClassUnloadRequest> classUnloadRequests();

    public List<ThreadStartRequest> threadStartRequests();

    public List<ThreadDeathRequest> threadDeathRequests();

    public List<ExceptionRequest> exceptionRequests();

    public List<BreakpointRequest> breakpointRequests();

    public List<AccessWatchpointRequest> accessWatchpointRequests();

    public List<ModificationWatchpointRequest> modificationWatchpointRequests();

    public List<MethodEntryRequest> methodEntryRequests();

    public List<MethodExitRequest> methodExitRequests();

    public List<MonitorContendedEnterRequest> monitorContendedEnterRequests();

    public List<MonitorContendedEnteredRequest> monitorContendedEnteredRequests();

    public List<MonitorWaitRequest> monitorWaitRequests();

    public List<MonitorWaitedRequest> monitorWaitedRequests();

    public List<VMDeathRequest> vmDeathRequests();
}

