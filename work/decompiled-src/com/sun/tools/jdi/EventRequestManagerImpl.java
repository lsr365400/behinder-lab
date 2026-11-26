/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.Location;
import com.sun.jdi.NativeMethodException;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.request.AccessWatchpointRequest;
import com.sun.jdi.request.BreakpointRequest;
import com.sun.jdi.request.ClassPrepareRequest;
import com.sun.jdi.request.ClassUnloadRequest;
import com.sun.jdi.request.DuplicateRequestException;
import com.sun.jdi.request.EventRequest;
import com.sun.jdi.request.EventRequestManager;
import com.sun.jdi.request.ExceptionRequest;
import com.sun.jdi.request.InvalidRequestStateException;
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
import com.sun.jdi.request.WatchpointRequest;
import com.sun.tools.jdi.ClassTypeImpl;
import com.sun.tools.jdi.FieldImpl;
import com.sun.tools.jdi.JDWP;
import com.sun.tools.jdi.JDWPException;
import com.sun.tools.jdi.MirrorImpl;
import com.sun.tools.jdi.ObjectReferenceImpl;
import com.sun.tools.jdi.ReferenceTypeImpl;
import com.sun.tools.jdi.ThreadReferenceImpl;
import com.sun.tools.jdi.VirtualMachineImpl;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

class EventRequestManagerImpl
extends MirrorImpl
implements EventRequestManager {
    List<? extends EventRequest>[] requestLists;
    private static int methodExitEventCmd = 0;

    static int JDWPtoJDISuspendPolicy(byte by) {
        switch (by) {
            case 2: {
                return 2;
            }
            case 1: {
                return 1;
            }
            case 0: {
                return 0;
            }
        }
        throw new IllegalArgumentException("Illegal policy constant: " + by);
    }

    static byte JDItoJDWPSuspendPolicy(int n) {
        switch (n) {
            case 2: {
                return 2;
            }
            case 1: {
                return 1;
            }
            case 0: {
                return 0;
            }
        }
        throw new IllegalArgumentException("Illegal policy constant: " + n);
    }

    @Override
    public boolean equals(Object object) {
        return this == object;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }

    EventRequestManagerImpl(VirtualMachine virtualMachine) {
        super(virtualMachine);
        int n;
        Field[] fieldArray = JDWP.EventKind.class.getDeclaredFields();
        int n2 = 0;
        for (n = 0; n < fieldArray.length; ++n) {
            int n3;
            try {
                n3 = fieldArray[n].getInt(null);
            } catch (IllegalAccessException illegalAccessException) {
                throw new RuntimeException("Got: " + illegalAccessException);
            }
            if (n3 <= n2) continue;
            n2 = n3;
        }
        this.requestLists = new List[n2 + 1];
        for (n = 0; n <= n2; ++n) {
            this.requestLists[n] = new ArrayList<EventRequest>();
        }
    }

    @Override
    public ClassPrepareRequest createClassPrepareRequest() {
        return new ClassPrepareRequestImpl();
    }

    @Override
    public ClassUnloadRequest createClassUnloadRequest() {
        return new ClassUnloadRequestImpl();
    }

    @Override
    public ExceptionRequest createExceptionRequest(ReferenceType referenceType, boolean bl, boolean bl2) {
        this.validateMirrorOrNull(referenceType);
        return new ExceptionRequestImpl(referenceType, bl, bl2);
    }

    @Override
    public StepRequest createStepRequest(ThreadReference threadReference, int n, int n2) {
        this.validateMirror(threadReference);
        return new StepRequestImpl(threadReference, n, n2);
    }

    @Override
    public ThreadDeathRequest createThreadDeathRequest() {
        return new ThreadDeathRequestImpl();
    }

    @Override
    public ThreadStartRequest createThreadStartRequest() {
        return new ThreadStartRequestImpl();
    }

    @Override
    public MethodEntryRequest createMethodEntryRequest() {
        return new MethodEntryRequestImpl();
    }

    @Override
    public MethodExitRequest createMethodExitRequest() {
        return new MethodExitRequestImpl();
    }

    @Override
    public MonitorContendedEnterRequest createMonitorContendedEnterRequest() {
        if (!this.vm.canRequestMonitorEvents()) {
            throw new UnsupportedOperationException("target VM does not support requesting Monitor events");
        }
        return new MonitorContendedEnterRequestImpl();
    }

    @Override
    public MonitorContendedEnteredRequest createMonitorContendedEnteredRequest() {
        if (!this.vm.canRequestMonitorEvents()) {
            throw new UnsupportedOperationException("target VM does not support requesting Monitor events");
        }
        return new MonitorContendedEnteredRequestImpl();
    }

    @Override
    public MonitorWaitRequest createMonitorWaitRequest() {
        if (!this.vm.canRequestMonitorEvents()) {
            throw new UnsupportedOperationException("target VM does not support requesting Monitor events");
        }
        return new MonitorWaitRequestImpl();
    }

    @Override
    public MonitorWaitedRequest createMonitorWaitedRequest() {
        if (!this.vm.canRequestMonitorEvents()) {
            throw new UnsupportedOperationException("target VM does not support requesting Monitor events");
        }
        return new MonitorWaitedRequestImpl();
    }

    @Override
    public BreakpointRequest createBreakpointRequest(Location location) {
        this.validateMirror(location);
        if (location.codeIndex() == -1L) {
            throw new NativeMethodException("Cannot set breakpoints on native methods");
        }
        return new BreakpointRequestImpl(location);
    }

    @Override
    public AccessWatchpointRequest createAccessWatchpointRequest(com.sun.jdi.Field field) {
        this.validateMirror(field);
        if (!this.vm.canWatchFieldAccess()) {
            throw new UnsupportedOperationException("target VM does not support access watchpoints");
        }
        return new AccessWatchpointRequestImpl(field);
    }

    @Override
    public ModificationWatchpointRequest createModificationWatchpointRequest(com.sun.jdi.Field field) {
        this.validateMirror(field);
        if (!this.vm.canWatchFieldModification()) {
            throw new UnsupportedOperationException("target VM does not support modification watchpoints");
        }
        return new ModificationWatchpointRequestImpl(field);
    }

    @Override
    public VMDeathRequest createVMDeathRequest() {
        if (!this.vm.canRequestVMDeathEvent()) {
            throw new UnsupportedOperationException("target VM does not support requesting VM death events");
        }
        return new VMDeathRequestImpl();
    }

    @Override
    public void deleteEventRequest(EventRequest eventRequest) {
        this.validateMirror(eventRequest);
        ((EventRequestImpl)eventRequest).delete();
    }

    @Override
    public void deleteEventRequests(List<? extends EventRequest> list) {
        this.validateMirrors(list);
        Iterator<? extends EventRequest> iterator2 = new ArrayList<EventRequest>(list).iterator();
        while (iterator2.hasNext()) {
            ((EventRequestImpl)iterator2.next()).delete();
        }
    }

    @Override
    public void deleteAllBreakpoints() {
        this.requestList(2).clear();
        try {
            JDWP.EventRequest.ClearAllBreakpoints.process(this.vm);
        } catch (JDWPException jDWPException) {
            throw jDWPException.toJDIException();
        }
    }

    @Override
    public List<StepRequest> stepRequests() {
        return this.unmodifiableRequestList(1);
    }

    @Override
    public List<ClassPrepareRequest> classPrepareRequests() {
        return this.unmodifiableRequestList(8);
    }

    @Override
    public List<ClassUnloadRequest> classUnloadRequests() {
        return this.unmodifiableRequestList(9);
    }

    @Override
    public List<ThreadStartRequest> threadStartRequests() {
        return this.unmodifiableRequestList(6);
    }

    @Override
    public List<ThreadDeathRequest> threadDeathRequests() {
        return this.unmodifiableRequestList(7);
    }

    @Override
    public List<ExceptionRequest> exceptionRequests() {
        return this.unmodifiableRequestList(4);
    }

    @Override
    public List<BreakpointRequest> breakpointRequests() {
        return this.unmodifiableRequestList(2);
    }

    @Override
    public List<AccessWatchpointRequest> accessWatchpointRequests() {
        return this.unmodifiableRequestList(20);
    }

    @Override
    public List<ModificationWatchpointRequest> modificationWatchpointRequests() {
        return this.unmodifiableRequestList(21);
    }

    @Override
    public List<MethodEntryRequest> methodEntryRequests() {
        return this.unmodifiableRequestList(40);
    }

    @Override
    public List<MethodExitRequest> methodExitRequests() {
        return this.unmodifiableRequestList(methodExitEventCmd);
    }

    @Override
    public List<MonitorContendedEnterRequest> monitorContendedEnterRequests() {
        return this.unmodifiableRequestList(43);
    }

    @Override
    public List<MonitorContendedEnteredRequest> monitorContendedEnteredRequests() {
        return this.unmodifiableRequestList(44);
    }

    @Override
    public List<MonitorWaitRequest> monitorWaitRequests() {
        return this.unmodifiableRequestList(45);
    }

    @Override
    public List<MonitorWaitedRequest> monitorWaitedRequests() {
        return this.unmodifiableRequestList(46);
    }

    @Override
    public List<VMDeathRequest> vmDeathRequests() {
        return this.unmodifiableRequestList(99);
    }

    List<? extends EventRequest> unmodifiableRequestList(int n) {
        return Collections.unmodifiableList(this.requestList(n));
    }

    EventRequest request(int n, int n2) {
        List<? extends EventRequest> list = this.requestList(n);
        for (int i = list.size() - 1; i >= 0; --i) {
            EventRequestImpl eventRequestImpl = (EventRequestImpl)list.get(i);
            if (eventRequestImpl.id != n2) continue;
            return eventRequestImpl;
        }
        return null;
    }

    List<? extends EventRequest> requestList(int n) {
        return this.requestLists[n];
    }

    class AccessWatchpointRequestImpl
    extends WatchpointRequestImpl
    implements AccessWatchpointRequest {
        AccessWatchpointRequestImpl(com.sun.jdi.Field field) {
            super(field);
            this.requestList().add(this);
        }

        @Override
        int eventCmd() {
            return 20;
        }

        @Override
        public String toString() {
            return "access watchpoint request " + this.field + this.state();
        }
    }

    class BreakpointRequestImpl
    extends ClassVisibleEventRequestImpl
    implements BreakpointRequest {
        private final Location location;

        BreakpointRequestImpl(Location location) {
            this.location = location;
            this.filters.add(0, JDWP.EventRequest.Set.Modifier.LocationOnly.create(location));
            this.requestList().add(this);
        }

        @Override
        public Location location() {
            return this.location;
        }

        @Override
        int eventCmd() {
            return 2;
        }

        @Override
        public String toString() {
            return "breakpoint request " + this.location() + this.state();
        }
    }

    class ClassPrepareRequestImpl
    extends ClassVisibleEventRequestImpl
    implements ClassPrepareRequest {
        ClassPrepareRequestImpl() {
            this.requestList().add(this);
        }

        @Override
        int eventCmd() {
            return 8;
        }

        @Override
        public synchronized void addSourceNameFilter(String string) {
            if (this.isEnabled() || this.deleted) {
                throw this.invalidState();
            }
            if (!this.vm.canUseSourceNameFilters()) {
                throw new UnsupportedOperationException("target does not support source name filters");
            }
            if (string == null) {
                throw new NullPointerException();
            }
            this.filters.add(JDWP.EventRequest.Set.Modifier.SourceNameMatch.create(string));
        }

        @Override
        public String toString() {
            return "class prepare request " + this.state();
        }
    }

    class ClassUnloadRequestImpl
    extends ClassVisibleEventRequestImpl
    implements ClassUnloadRequest {
        ClassUnloadRequestImpl() {
            this.requestList().add(this);
        }

        @Override
        int eventCmd() {
            return 9;
        }

        @Override
        public String toString() {
            return "class unload request " + this.state();
        }
    }

    abstract class ClassVisibleEventRequestImpl
    extends ThreadVisibleEventRequestImpl {
        ClassVisibleEventRequestImpl() {
        }

        public synchronized void addClassFilter(ReferenceType referenceType) {
            this.validateMirror(referenceType);
            if (this.isEnabled() || this.deleted) {
                throw this.invalidState();
            }
            this.filters.add(JDWP.EventRequest.Set.Modifier.ClassOnly.create((ReferenceTypeImpl)referenceType));
        }

        public synchronized void addClassFilter(String string) {
            if (this.isEnabled() || this.deleted) {
                throw this.invalidState();
            }
            if (string == null) {
                throw new NullPointerException();
            }
            this.filters.add(JDWP.EventRequest.Set.Modifier.ClassMatch.create(string));
        }

        public synchronized void addClassExclusionFilter(String string) {
            if (this.isEnabled() || this.deleted) {
                throw this.invalidState();
            }
            if (string == null) {
                throw new NullPointerException();
            }
            this.filters.add(JDWP.EventRequest.Set.Modifier.ClassExclude.create(string));
        }

        public synchronized void addInstanceFilter(ObjectReference objectReference) {
            this.validateMirror(objectReference);
            if (this.isEnabled() || this.deleted) {
                throw this.invalidState();
            }
            if (!this.vm.canUseInstanceFilters()) {
                throw new UnsupportedOperationException("target does not support instance filters");
            }
            this.filters.add(JDWP.EventRequest.Set.Modifier.InstanceOnly.create((ObjectReferenceImpl)objectReference));
        }
    }

    abstract class EventRequestImpl
    extends MirrorImpl
    implements EventRequest {
        int id;
        List<Object> filters;
        boolean isEnabled;
        boolean deleted;
        byte suspendPolicy;
        private Map<Object, Object> clientProperties;

        EventRequestImpl() {
            super(EventRequestManagerImpl.this.vm);
            this.filters = new ArrayList<Object>();
            this.isEnabled = false;
            this.deleted = false;
            this.suspendPolicy = (byte)2;
            this.clientProperties = null;
        }

        @Override
        public boolean equals(Object object) {
            return this == object;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }

        abstract int eventCmd();

        InvalidRequestStateException invalidState() {
            return new InvalidRequestStateException(this.toString());
        }

        String state() {
            return this.deleted ? " (deleted)" : (this.isEnabled() ? " (enabled)" : " (disabled)");
        }

        List requestList() {
            return EventRequestManagerImpl.this.requestList(this.eventCmd());
        }

        void delete() {
            if (!this.deleted) {
                this.requestList().remove(this);
                this.disable();
                this.deleted = true;
            }
        }

        @Override
        public boolean isEnabled() {
            return this.isEnabled;
        }

        @Override
        public void enable() {
            this.setEnabled(true);
        }

        @Override
        public void disable() {
            this.setEnabled(false);
        }

        @Override
        public synchronized void setEnabled(boolean bl) {
            if (this.deleted) {
                throw this.invalidState();
            }
            if (bl != this.isEnabled) {
                if (this.isEnabled) {
                    this.clear();
                } else {
                    this.set();
                }
            }
        }

        @Override
        public synchronized void addCountFilter(int n) {
            if (this.isEnabled() || this.deleted) {
                throw this.invalidState();
            }
            if (n < 1) {
                throw new IllegalArgumentException("count is less than one");
            }
            this.filters.add(JDWP.EventRequest.Set.Modifier.Count.create(n));
        }

        @Override
        public void setSuspendPolicy(int n) {
            if (this.isEnabled() || this.deleted) {
                throw this.invalidState();
            }
            this.suspendPolicy = EventRequestManagerImpl.JDItoJDWPSuspendPolicy(n);
        }

        @Override
        public int suspendPolicy() {
            return EventRequestManagerImpl.JDWPtoJDISuspendPolicy(this.suspendPolicy);
        }

        synchronized void set() {
            JDWP.EventRequest.Set.Modifier[] modifierArray = this.filters.toArray(new JDWP.EventRequest.Set.Modifier[this.filters.size()]);
            try {
                this.id = JDWP.EventRequest.Set.process((VirtualMachineImpl)this.vm, (byte)((byte)this.eventCmd()), (byte)this.suspendPolicy, (JDWP.EventRequest.Set.Modifier[])modifierArray).requestID;
            } catch (JDWPException jDWPException) {
                throw jDWPException.toJDIException();
            }
            this.isEnabled = true;
        }

        synchronized void clear() {
            try {
                JDWP.EventRequest.Clear.process(this.vm, (byte)this.eventCmd(), this.id);
            } catch (JDWPException jDWPException) {
                throw jDWPException.toJDIException();
            }
            this.isEnabled = false;
        }

        private Map<Object, Object> getProperties() {
            if (this.clientProperties == null) {
                this.clientProperties = new HashMap<Object, Object>(2);
            }
            return this.clientProperties;
        }

        @Override
        public final Object getProperty(Object object) {
            if (this.clientProperties == null) {
                return null;
            }
            return this.getProperties().get(object);
        }

        @Override
        public final void putProperty(Object object, Object object2) {
            if (object2 != null) {
                this.getProperties().put(object, object2);
            } else {
                this.getProperties().remove(object);
            }
        }
    }

    class ExceptionRequestImpl
    extends ClassVisibleEventRequestImpl
    implements ExceptionRequest {
        ReferenceType exception = null;
        boolean caught = true;
        boolean uncaught = true;

        ExceptionRequestImpl(ReferenceType referenceType, boolean bl, boolean bl2) {
            this.exception = referenceType;
            this.caught = bl;
            this.uncaught = bl2;
            ReferenceTypeImpl referenceTypeImpl = this.exception == null ? new ClassTypeImpl(this.vm, 0L) : (ReferenceTypeImpl)this.exception;
            this.filters.add(JDWP.EventRequest.Set.Modifier.ExceptionOnly.create(referenceTypeImpl, this.caught, this.uncaught));
            this.requestList().add(this);
        }

        @Override
        public ReferenceType exception() {
            return this.exception;
        }

        @Override
        public boolean notifyCaught() {
            return this.caught;
        }

        @Override
        public boolean notifyUncaught() {
            return this.uncaught;
        }

        @Override
        int eventCmd() {
            return 4;
        }

        @Override
        public String toString() {
            return "exception request " + this.exception() + this.state();
        }
    }

    class MethodEntryRequestImpl
    extends ClassVisibleEventRequestImpl
    implements MethodEntryRequest {
        MethodEntryRequestImpl() {
            this.requestList().add(this);
        }

        @Override
        int eventCmd() {
            return 40;
        }

        @Override
        public String toString() {
            return "method entry request " + this.state();
        }
    }

    class MethodExitRequestImpl
    extends ClassVisibleEventRequestImpl
    implements MethodExitRequest {
        MethodExitRequestImpl() {
            if (methodExitEventCmd == 0) {
                if (this.vm.canGetMethodReturnValues()) {
                    methodExitEventCmd = 42;
                } else {
                    methodExitEventCmd = 41;
                }
            }
            this.requestList().add(this);
        }

        @Override
        int eventCmd() {
            return methodExitEventCmd;
        }

        @Override
        public String toString() {
            return "method exit request " + this.state();
        }
    }

    class ModificationWatchpointRequestImpl
    extends WatchpointRequestImpl
    implements ModificationWatchpointRequest {
        ModificationWatchpointRequestImpl(com.sun.jdi.Field field) {
            super(field);
            this.requestList().add(this);
        }

        @Override
        int eventCmd() {
            return 21;
        }

        @Override
        public String toString() {
            return "modification watchpoint request " + this.field + this.state();
        }
    }

    class MonitorContendedEnterRequestImpl
    extends ClassVisibleEventRequestImpl
    implements MonitorContendedEnterRequest {
        MonitorContendedEnterRequestImpl() {
            this.requestList().add(this);
        }

        @Override
        int eventCmd() {
            return 43;
        }

        @Override
        public String toString() {
            return "monitor contended enter request " + this.state();
        }
    }

    class MonitorContendedEnteredRequestImpl
    extends ClassVisibleEventRequestImpl
    implements MonitorContendedEnteredRequest {
        MonitorContendedEnteredRequestImpl() {
            this.requestList().add(this);
        }

        @Override
        int eventCmd() {
            return 44;
        }

        @Override
        public String toString() {
            return "monitor contended entered request " + this.state();
        }
    }

    class MonitorWaitRequestImpl
    extends ClassVisibleEventRequestImpl
    implements MonitorWaitRequest {
        MonitorWaitRequestImpl() {
            this.requestList().add(this);
        }

        @Override
        int eventCmd() {
            return 45;
        }

        @Override
        public String toString() {
            return "monitor wait request " + this.state();
        }
    }

    class MonitorWaitedRequestImpl
    extends ClassVisibleEventRequestImpl
    implements MonitorWaitedRequest {
        MonitorWaitedRequestImpl() {
            this.requestList().add(this);
        }

        @Override
        int eventCmd() {
            return 46;
        }

        @Override
        public String toString() {
            return "monitor waited request " + this.state();
        }
    }

    class StepRequestImpl
    extends ClassVisibleEventRequestImpl
    implements StepRequest {
        ThreadReferenceImpl thread;
        int size;
        int depth;

        StepRequestImpl(ThreadReference threadReference, int n, int n2) {
            int n3;
            int n4;
            this.thread = (ThreadReferenceImpl)threadReference;
            this.size = n;
            this.depth = n2;
            switch (n) {
                case -1: {
                    n4 = 0;
                    break;
                }
                case -2: {
                    n4 = 1;
                    break;
                }
                default: {
                    throw new IllegalArgumentException("Invalid step size");
                }
            }
            switch (n2) {
                case 1: {
                    n3 = 0;
                    break;
                }
                case 2: {
                    n3 = 1;
                    break;
                }
                case 3: {
                    n3 = 2;
                    break;
                }
                default: {
                    throw new IllegalArgumentException("Invalid step depth");
                }
            }
            List<StepRequest> list = EventRequestManagerImpl.this.stepRequests();
            for (StepRequest stepRequest : list) {
                if (stepRequest == this || !stepRequest.isEnabled() || !stepRequest.thread().equals(threadReference)) continue;
                throw new DuplicateRequestException("Only one step request allowed per thread");
            }
            this.filters.add(JDWP.EventRequest.Set.Modifier.Step.create(this.thread, n4, n3));
            this.requestList().add(this);
        }

        @Override
        public int depth() {
            return this.depth;
        }

        @Override
        public int size() {
            return this.size;
        }

        @Override
        public ThreadReference thread() {
            return this.thread;
        }

        @Override
        int eventCmd() {
            return 1;
        }

        @Override
        public String toString() {
            return "step request " + this.thread() + this.state();
        }
    }

    class ThreadDeathRequestImpl
    extends ThreadVisibleEventRequestImpl
    implements ThreadDeathRequest {
        ThreadDeathRequestImpl() {
            this.requestList().add(this);
        }

        @Override
        int eventCmd() {
            return 7;
        }

        @Override
        public String toString() {
            return "thread death request " + this.state();
        }
    }

    class ThreadStartRequestImpl
    extends ThreadVisibleEventRequestImpl
    implements ThreadStartRequest {
        ThreadStartRequestImpl() {
            this.requestList().add(this);
        }

        @Override
        int eventCmd() {
            return 6;
        }

        @Override
        public String toString() {
            return "thread start request " + this.state();
        }
    }

    abstract class ThreadVisibleEventRequestImpl
    extends EventRequestImpl {
        ThreadVisibleEventRequestImpl() {
        }

        public synchronized void addThreadFilter(ThreadReference threadReference) {
            this.validateMirror(threadReference);
            if (this.isEnabled() || this.deleted) {
                throw this.invalidState();
            }
            this.filters.add(JDWP.EventRequest.Set.Modifier.ThreadOnly.create((ThreadReferenceImpl)threadReference));
        }
    }

    class VMDeathRequestImpl
    extends EventRequestImpl
    implements VMDeathRequest {
        VMDeathRequestImpl() {
            this.requestList().add(this);
        }

        @Override
        int eventCmd() {
            return 99;
        }

        @Override
        public String toString() {
            return "VM death request " + this.state();
        }
    }

    abstract class WatchpointRequestImpl
    extends ClassVisibleEventRequestImpl
    implements WatchpointRequest {
        final com.sun.jdi.Field field;

        WatchpointRequestImpl(com.sun.jdi.Field field) {
            this.field = field;
            this.filters.add(0, JDWP.EventRequest.Set.Modifier.FieldOnly.create((ReferenceTypeImpl)field.declaringType(), ((FieldImpl)field).ref()));
        }

        @Override
        public com.sun.jdi.Field field() {
            return this.field;
        }
    }
}

