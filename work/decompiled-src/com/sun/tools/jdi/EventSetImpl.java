/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.Field;
import com.sun.jdi.InternalException;
import com.sun.jdi.Locatable;
import com.sun.jdi.Location;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.VMDisconnectedException;
import com.sun.jdi.Value;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.event.AccessWatchpointEvent;
import com.sun.jdi.event.BreakpointEvent;
import com.sun.jdi.event.ClassPrepareEvent;
import com.sun.jdi.event.ClassUnloadEvent;
import com.sun.jdi.event.Event;
import com.sun.jdi.event.EventIterator;
import com.sun.jdi.event.EventSet;
import com.sun.jdi.event.ExceptionEvent;
import com.sun.jdi.event.MethodEntryEvent;
import com.sun.jdi.event.MethodExitEvent;
import com.sun.jdi.event.ModificationWatchpointEvent;
import com.sun.jdi.event.MonitorContendedEnterEvent;
import com.sun.jdi.event.MonitorContendedEnteredEvent;
import com.sun.jdi.event.MonitorWaitEvent;
import com.sun.jdi.event.MonitorWaitedEvent;
import com.sun.jdi.event.StepEvent;
import com.sun.jdi.event.ThreadDeathEvent;
import com.sun.jdi.event.ThreadStartEvent;
import com.sun.jdi.event.VMDeathEvent;
import com.sun.jdi.event.VMDisconnectEvent;
import com.sun.jdi.event.VMStartEvent;
import com.sun.jdi.event.WatchpointEvent;
import com.sun.jdi.request.EventRequest;
import com.sun.tools.jdi.EventDestination;
import com.sun.tools.jdi.EventRequestManagerImpl;
import com.sun.tools.jdi.JDWP;
import com.sun.tools.jdi.MirrorImpl;
import com.sun.tools.jdi.Packet;
import com.sun.tools.jdi.PacketStream;
import com.sun.tools.jdi.ReferenceTypeImpl;
import com.sun.tools.jdi.VirtualMachineImpl;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Spliterator;
import java.util.Spliterators;

public class EventSetImpl
extends ArrayList<Event>
implements EventSet {
    private static final long serialVersionUID = -4857338819787924570L;
    private VirtualMachineImpl vm;
    private Packet pkt;
    private byte suspendPolicy;
    private EventSetImpl internalEventSet;

    @Override
    public String toString() {
        String string = "event set, policy:" + this.suspendPolicy + ", count:" + this.size() + " = {";
        boolean bl = true;
        for (Event event : this) {
            if (!bl) {
                string = string + ", ";
            }
            string = string + event.toString();
            bl = false;
        }
        string = string + "}";
        return string;
    }

    EventSetImpl(VirtualMachine virtualMachine, Packet packet) {
        this.vm = (VirtualMachineImpl)virtualMachine;
        this.pkt = packet;
    }

    EventSetImpl(VirtualMachine virtualMachine, byte by) {
        this(virtualMachine, null);
        this.suspendPolicy = 0;
        switch (by) {
            case 100: {
                this.addEvent(new VMDisconnectEventImpl());
                break;
            }
            default: {
                throw new InternalException("Bad singleton event code");
            }
        }
    }

    private void addEvent(EventImpl eventImpl) {
        super.add(eventImpl);
    }

    synchronized void build() {
        if (this.pkt == null) {
            return;
        }
        PacketStream packetStream = new PacketStream(this.vm, this.pkt);
        JDWP.Event.Composite composite = new JDWP.Event.Composite(this.vm, packetStream);
        this.suspendPolicy = composite.suspendPolicy;
        if ((this.vm.traceFlags & 4) != 0) {
            switch (this.suspendPolicy) {
                case 2: {
                    this.vm.printTrace("EventSet: SUSPEND_ALL");
                    break;
                }
                case 1: {
                    this.vm.printTrace("EventSet: SUSPEND_EVENT_THREAD");
                    break;
                }
                case 0: {
                    this.vm.printTrace("EventSet: SUSPEND_NONE");
                }
            }
        }
        ThreadReference threadReference = null;
        block12: for (int i = 0; i < composite.events.length; ++i) {
            EventImpl eventImpl = this.createEvent(composite.events[i]);
            if ((this.vm.traceFlags & 4) != 0) {
                try {
                    this.vm.printTrace("Event: " + eventImpl);
                } catch (VMDisconnectedException vMDisconnectedException) {
                    // empty catch block
                }
            }
            switch (eventImpl.destination()) {
                case UNKNOWN_EVENT: {
                    if (!(eventImpl instanceof ThreadedEventImpl) || this.suspendPolicy != 1) continue block12;
                    threadReference = ((ThreadedEventImpl)eventImpl).thread();
                    continue block12;
                }
                case CLIENT_EVENT: {
                    this.addEvent(eventImpl);
                    continue block12;
                }
                case INTERNAL_EVENT: {
                    if (this.internalEventSet == null) {
                        this.internalEventSet = new EventSetImpl((VirtualMachine)this.vm, null);
                    }
                    this.internalEventSet.addEvent(eventImpl);
                    continue block12;
                }
                default: {
                    throw new InternalException("Invalid event destination");
                }
            }
        }
        this.pkt = null;
        if (super.size() == 0) {
            if (this.suspendPolicy == 2) {
                this.vm.resume();
            } else if (this.suspendPolicy == 1 && threadReference != null) {
                threadReference.resume();
            }
            this.suspendPolicy = 0;
        }
    }

    EventSet userFilter() {
        return this;
    }

    EventSet internalFilter() {
        return this.internalEventSet;
    }

    EventImpl createEvent(JDWP.Event.Composite.Events events) {
        JDWP.Event.Composite.Events.EventsCommon eventsCommon = events.aEventsCommon;
        switch (events.eventKind) {
            case 6: {
                return new ThreadStartEventImpl((JDWP.Event.Composite.Events.ThreadStart)eventsCommon);
            }
            case 7: {
                return new ThreadDeathEventImpl((JDWP.Event.Composite.Events.ThreadDeath)eventsCommon);
            }
            case 4: {
                return new ExceptionEventImpl((JDWP.Event.Composite.Events.Exception)eventsCommon);
            }
            case 2: {
                return new BreakpointEventImpl((JDWP.Event.Composite.Events.Breakpoint)eventsCommon);
            }
            case 40: {
                return new MethodEntryEventImpl((JDWP.Event.Composite.Events.MethodEntry)eventsCommon);
            }
            case 41: {
                return new MethodExitEventImpl((JDWP.Event.Composite.Events.MethodExit)eventsCommon);
            }
            case 42: {
                return new MethodExitEventImpl((JDWP.Event.Composite.Events.MethodExitWithReturnValue)eventsCommon);
            }
            case 20: {
                return new AccessWatchpointEventImpl((JDWP.Event.Composite.Events.FieldAccess)eventsCommon);
            }
            case 21: {
                return new ModificationWatchpointEventImpl((JDWP.Event.Composite.Events.FieldModification)eventsCommon);
            }
            case 1: {
                return new StepEventImpl((JDWP.Event.Composite.Events.SingleStep)eventsCommon);
            }
            case 8: {
                return new ClassPrepareEventImpl((JDWP.Event.Composite.Events.ClassPrepare)eventsCommon);
            }
            case 9: {
                return new ClassUnloadEventImpl((JDWP.Event.Composite.Events.ClassUnload)eventsCommon);
            }
            case 43: {
                return new MonitorContendedEnterEventImpl((JDWP.Event.Composite.Events.MonitorContendedEnter)eventsCommon);
            }
            case 44: {
                return new MonitorContendedEnteredEventImpl((JDWP.Event.Composite.Events.MonitorContendedEntered)eventsCommon);
            }
            case 45: {
                return new MonitorWaitEventImpl((JDWP.Event.Composite.Events.MonitorWait)eventsCommon);
            }
            case 46: {
                return new MonitorWaitedEventImpl((JDWP.Event.Composite.Events.MonitorWaited)eventsCommon);
            }
            case 90: {
                return new VMStartEventImpl((JDWP.Event.Composite.Events.VMStart)eventsCommon);
            }
            case 99: {
                return new VMDeathEventImpl((JDWP.Event.Composite.Events.VMDeath)eventsCommon);
            }
        }
        System.err.println("Ignoring event cmd " + events.eventKind + " from the VM");
        return null;
    }

    @Override
    public VirtualMachine virtualMachine() {
        return this.vm;
    }

    @Override
    public int suspendPolicy() {
        return EventRequestManagerImpl.JDWPtoJDISuspendPolicy(this.suspendPolicy);
    }

    private ThreadReference eventThread() {
        for (Event event : this) {
            if (!(event instanceof ThreadedEventImpl)) continue;
            return ((ThreadedEventImpl)event).thread();
        }
        return null;
    }

    @Override
    public void resume() {
        switch (this.suspendPolicy()) {
            case 2: {
                this.vm.resume();
                break;
            }
            case 1: {
                ThreadReference threadReference = this.eventThread();
                if (threadReference == null) {
                    throw new InternalException("Inconsistent suspend policy");
                }
                threadReference.resume();
                break;
            }
            case 0: {
                break;
            }
            default: {
                throw new InternalException("Invalid suspend policy");
            }
        }
    }

    @Override
    public Iterator<Event> iterator() {
        return new Itr();
    }

    @Override
    public EventIterator eventIterator() {
        return new Itr();
    }

    @Override
    public Spliterator<Event> spliterator() {
        return Spliterators.spliterator(this, 1);
    }

    @Override
    public boolean add(Event event) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(Object object) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(Collection<? extends Event> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(Collection<?> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(Collection<?> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    class AccessWatchpointEventImpl
    extends WatchpointEventImpl
    implements AccessWatchpointEvent {
        AccessWatchpointEventImpl(JDWP.Event.Composite.Events.FieldAccess fieldAccess) {
            super(fieldAccess, fieldAccess.requestID, fieldAccess.thread, fieldAccess.location, fieldAccess.refTypeTag, fieldAccess.typeID, fieldAccess.fieldID, fieldAccess.object);
        }

        @Override
        String eventName() {
            return "AccessWatchpoint";
        }
    }

    class BreakpointEventImpl
    extends LocatableEventImpl
    implements BreakpointEvent {
        BreakpointEventImpl(JDWP.Event.Composite.Events.Breakpoint breakpoint) {
            super(breakpoint, breakpoint.requestID, breakpoint.thread, breakpoint.location);
        }

        @Override
        String eventName() {
            return "BreakpointEvent";
        }
    }

    class ClassPrepareEventImpl
    extends ThreadedEventImpl
    implements ClassPrepareEvent {
        private ReferenceType referenceType;

        ClassPrepareEventImpl(JDWP.Event.Composite.Events.ClassPrepare classPrepare) {
            super(classPrepare, classPrepare.requestID, classPrepare.thread);
            this.referenceType = this.vm.referenceType(classPrepare.typeID, classPrepare.refTypeTag, classPrepare.signature);
            ((ReferenceTypeImpl)this.referenceType).setStatus(classPrepare.status);
        }

        @Override
        public ReferenceType referenceType() {
            return this.referenceType;
        }

        @Override
        String eventName() {
            return "ClassPrepareEvent";
        }
    }

    class ClassUnloadEventImpl
    extends EventImpl
    implements ClassUnloadEvent {
        private String classSignature;

        ClassUnloadEventImpl(JDWP.Event.Composite.Events.ClassUnload classUnload) {
            super(classUnload, classUnload.requestID);
            this.classSignature = classUnload.signature;
        }

        @Override
        public String className() {
            return this.classSignature.substring(1, this.classSignature.length() - 1).replace('/', '.');
        }

        @Override
        public String classSignature() {
            return this.classSignature;
        }

        @Override
        String eventName() {
            return "ClassUnloadEvent";
        }
    }

    abstract class EventImpl
    extends MirrorImpl
    implements Event {
        private final byte eventCmd;
        private final int requestID;
        private final EventRequest request;

        protected EventImpl(JDWP.Event.Composite.Events.EventsCommon eventsCommon, int n) {
            super(EventSetImpl.this.vm);
            this.eventCmd = eventsCommon.eventKind();
            this.requestID = n;
            EventRequestManagerImpl eventRequestManagerImpl = EventSetImpl.this.vm.eventRequestManagerImpl();
            this.request = eventRequestManagerImpl.request(this.eventCmd, n);
        }

        @Override
        public boolean equals(Object object) {
            return this == object;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }

        protected EventImpl(byte by) {
            super(EventSetImpl.this.vm);
            this.eventCmd = by;
            this.requestID = 0;
            this.request = null;
        }

        @Override
        public EventRequest request() {
            return this.request;
        }

        int requestID() {
            return this.requestID;
        }

        EventDestination destination() {
            if (this.requestID == 0) {
                return EventDestination.CLIENT_EVENT;
            }
            if (this.request == null) {
                EventRequestManagerImpl eventRequestManagerImpl = this.vm.getInternalEventRequestManager();
                if (eventRequestManagerImpl.request(this.eventCmd, this.requestID) != null) {
                    return EventDestination.INTERNAL_EVENT;
                }
                return EventDestination.UNKNOWN_EVENT;
            }
            if (this.request.isEnabled()) {
                return EventDestination.CLIENT_EVENT;
            }
            return EventDestination.UNKNOWN_EVENT;
        }

        abstract String eventName();

        @Override
        public String toString() {
            return this.eventName();
        }
    }

    class ExceptionEventImpl
    extends LocatableEventImpl
    implements ExceptionEvent {
        private ObjectReference exception;
        private Location catchLocation;

        ExceptionEventImpl(JDWP.Event.Composite.Events.Exception exception) {
            super(exception, exception.requestID, exception.thread, exception.location);
            this.exception = exception.exception;
            this.catchLocation = exception.catchLocation;
        }

        @Override
        public ObjectReference exception() {
            return this.exception;
        }

        @Override
        public Location catchLocation() {
            return this.catchLocation;
        }

        @Override
        String eventName() {
            return "ExceptionEvent";
        }
    }

    public class Itr
    implements EventIterator {
        int cursor = 0;

        @Override
        public boolean hasNext() {
            return this.cursor != EventSetImpl.this.size();
        }

        @Override
        public Event next() {
            try {
                Event event = (Event)EventSetImpl.this.get(this.cursor);
                ++this.cursor;
                return event;
            } catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                throw new NoSuchElementException();
            }
        }

        @Override
        public Event nextEvent() {
            return this.next();
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

    abstract class LocatableEventImpl
    extends ThreadedEventImpl
    implements Locatable {
        private Location location;

        LocatableEventImpl(JDWP.Event.Composite.Events.EventsCommon eventsCommon, int n, ThreadReference threadReference, Location location) {
            super(eventsCommon, n, threadReference);
            this.location = location;
        }

        @Override
        public Location location() {
            return this.location;
        }

        public Method method() {
            return this.location.method();
        }

        @Override
        public String toString() {
            return this.eventName() + "@" + (this.location() == null ? " null" : this.location().toString()) + " in thread " + this.thread().name();
        }
    }

    class MethodEntryEventImpl
    extends LocatableEventImpl
    implements MethodEntryEvent {
        MethodEntryEventImpl(JDWP.Event.Composite.Events.MethodEntry methodEntry) {
            super(methodEntry, methodEntry.requestID, methodEntry.thread, methodEntry.location);
        }

        @Override
        String eventName() {
            return "MethodEntryEvent";
        }
    }

    class MethodExitEventImpl
    extends LocatableEventImpl
    implements MethodExitEvent {
        private Value returnVal;

        MethodExitEventImpl(JDWP.Event.Composite.Events.MethodExit methodExit) {
            super(methodExit, methodExit.requestID, methodExit.thread, methodExit.location);
            this.returnVal = null;
        }

        MethodExitEventImpl(JDWP.Event.Composite.Events.MethodExitWithReturnValue methodExitWithReturnValue) {
            super(methodExitWithReturnValue, methodExitWithReturnValue.requestID, methodExitWithReturnValue.thread, methodExitWithReturnValue.location);
            this.returnVal = null;
            this.returnVal = methodExitWithReturnValue.value;
        }

        @Override
        String eventName() {
            return "MethodExitEvent";
        }

        @Override
        public Value returnValue() {
            if (!this.vm.canGetMethodReturnValues()) {
                throw new UnsupportedOperationException("target does not support return values in MethodExit events");
            }
            return this.returnVal;
        }
    }

    class ModificationWatchpointEventImpl
    extends WatchpointEventImpl
    implements ModificationWatchpointEvent {
        Value newValue;

        ModificationWatchpointEventImpl(JDWP.Event.Composite.Events.FieldModification fieldModification) {
            super(fieldModification, fieldModification.requestID, fieldModification.thread, fieldModification.location, fieldModification.refTypeTag, fieldModification.typeID, fieldModification.fieldID, fieldModification.object);
            this.newValue = fieldModification.valueToBe;
        }

        @Override
        public Value valueToBe() {
            return this.newValue;
        }

        @Override
        String eventName() {
            return "ModificationWatchpoint";
        }
    }

    class MonitorContendedEnterEventImpl
    extends LocatableEventImpl
    implements MonitorContendedEnterEvent {
        private ObjectReference monitor;

        MonitorContendedEnterEventImpl(JDWP.Event.Composite.Events.MonitorContendedEnter monitorContendedEnter) {
            super(monitorContendedEnter, monitorContendedEnter.requestID, monitorContendedEnter.thread, monitorContendedEnter.location);
            this.monitor = null;
            this.monitor = monitorContendedEnter.object;
        }

        @Override
        String eventName() {
            return "MonitorContendedEnter";
        }

        @Override
        public ObjectReference monitor() {
            return this.monitor;
        }
    }

    class MonitorContendedEnteredEventImpl
    extends LocatableEventImpl
    implements MonitorContendedEnteredEvent {
        private ObjectReference monitor;

        MonitorContendedEnteredEventImpl(JDWP.Event.Composite.Events.MonitorContendedEntered monitorContendedEntered) {
            super(monitorContendedEntered, monitorContendedEntered.requestID, monitorContendedEntered.thread, monitorContendedEntered.location);
            this.monitor = null;
            this.monitor = monitorContendedEntered.object;
        }

        @Override
        String eventName() {
            return "MonitorContendedEntered";
        }

        @Override
        public ObjectReference monitor() {
            return this.monitor;
        }
    }

    class MonitorWaitEventImpl
    extends LocatableEventImpl
    implements MonitorWaitEvent {
        private ObjectReference monitor;
        private long timeout;

        MonitorWaitEventImpl(JDWP.Event.Composite.Events.MonitorWait monitorWait) {
            super(monitorWait, monitorWait.requestID, monitorWait.thread, monitorWait.location);
            this.monitor = null;
            this.monitor = monitorWait.object;
            this.timeout = monitorWait.timeout;
        }

        @Override
        String eventName() {
            return "MonitorWait";
        }

        @Override
        public ObjectReference monitor() {
            return this.monitor;
        }

        @Override
        public long timeout() {
            return this.timeout;
        }
    }

    class MonitorWaitedEventImpl
    extends LocatableEventImpl
    implements MonitorWaitedEvent {
        private ObjectReference monitor;
        private boolean timed_out;

        MonitorWaitedEventImpl(JDWP.Event.Composite.Events.MonitorWaited monitorWaited) {
            super(monitorWaited, monitorWaited.requestID, monitorWaited.thread, monitorWaited.location);
            this.monitor = null;
            this.monitor = monitorWaited.object;
            this.timed_out = monitorWaited.timed_out;
        }

        @Override
        String eventName() {
            return "MonitorWaited";
        }

        @Override
        public ObjectReference monitor() {
            return this.monitor;
        }

        @Override
        public boolean timedout() {
            return this.timed_out;
        }
    }

    class StepEventImpl
    extends LocatableEventImpl
    implements StepEvent {
        StepEventImpl(JDWP.Event.Composite.Events.SingleStep singleStep) {
            super(singleStep, singleStep.requestID, singleStep.thread, singleStep.location);
        }

        @Override
        String eventName() {
            return "StepEvent";
        }
    }

    class ThreadDeathEventImpl
    extends ThreadedEventImpl
    implements ThreadDeathEvent {
        ThreadDeathEventImpl(JDWP.Event.Composite.Events.ThreadDeath threadDeath) {
            super(threadDeath, threadDeath.requestID, threadDeath.thread);
        }

        @Override
        String eventName() {
            return "ThreadDeathEvent";
        }
    }

    class ThreadStartEventImpl
    extends ThreadedEventImpl
    implements ThreadStartEvent {
        ThreadStartEventImpl(JDWP.Event.Composite.Events.ThreadStart threadStart) {
            super(threadStart, threadStart.requestID, threadStart.thread);
        }

        @Override
        String eventName() {
            return "ThreadStartEvent";
        }
    }

    abstract class ThreadedEventImpl
    extends EventImpl {
        private ThreadReference thread;

        ThreadedEventImpl(JDWP.Event.Composite.Events.EventsCommon eventsCommon, int n, ThreadReference threadReference) {
            super(eventsCommon, n);
            this.thread = threadReference;
        }

        public ThreadReference thread() {
            return this.thread;
        }

        @Override
        public String toString() {
            return this.eventName() + " in thread " + this.thread.name();
        }
    }

    class VMDeathEventImpl
    extends EventImpl
    implements VMDeathEvent {
        VMDeathEventImpl(JDWP.Event.Composite.Events.VMDeath vMDeath) {
            super(vMDeath, vMDeath.requestID);
        }

        @Override
        String eventName() {
            return "VMDeathEvent";
        }
    }

    class VMDisconnectEventImpl
    extends EventImpl
    implements VMDisconnectEvent {
        VMDisconnectEventImpl() {
            super((byte)100);
        }

        @Override
        String eventName() {
            return "VMDisconnectEvent";
        }
    }

    class VMStartEventImpl
    extends ThreadedEventImpl
    implements VMStartEvent {
        VMStartEventImpl(JDWP.Event.Composite.Events.VMStart vMStart) {
            super(vMStart, vMStart.requestID, vMStart.thread);
        }

        @Override
        String eventName() {
            return "VMStartEvent";
        }
    }

    abstract class WatchpointEventImpl
    extends LocatableEventImpl
    implements WatchpointEvent {
        private final ReferenceTypeImpl refType;
        private final long fieldID;
        private final ObjectReference object;
        private Field field;

        WatchpointEventImpl(JDWP.Event.Composite.Events.EventsCommon eventsCommon, int n, ThreadReference threadReference, Location location, byte by, long l, long l2, ObjectReference objectReference) {
            super(eventsCommon, n, threadReference, location);
            this.field = null;
            this.refType = this.vm.referenceType(l, by);
            this.fieldID = l2;
            this.object = objectReference;
        }

        @Override
        public Field field() {
            if (this.field == null) {
                this.field = this.refType.getFieldMirror(this.fieldID);
            }
            return this.field;
        }

        @Override
        public ObjectReference object() {
            return this.object;
        }

        @Override
        public Value valueCurrent() {
            if (this.object == null) {
                return this.refType.getValue(this.field());
            }
            return this.object.getValue(this.field());
        }
    }
}

