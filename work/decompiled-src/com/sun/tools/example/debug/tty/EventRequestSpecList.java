/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.example.debug.tty;

import com.sun.jdi.event.ClassPrepareEvent;
import com.sun.jdi.request.EventRequest;
import com.sun.tools.example.debug.tty.AccessWatchpointSpec;
import com.sun.tools.example.debug.tty.BreakpointSpec;
import com.sun.tools.example.debug.tty.EventRequestSpec;
import com.sun.tools.example.debug.tty.ExceptionSpec;
import com.sun.tools.example.debug.tty.MalformedMemberNameException;
import com.sun.tools.example.debug.tty.MessageOutput;
import com.sun.tools.example.debug.tty.ModificationWatchpointSpec;
import com.sun.tools.example.debug.tty.PatternReferenceTypeSpec;
import com.sun.tools.example.debug.tty.WatchpointSpec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class EventRequestSpecList {
    private static final int statusResolved = 1;
    private static final int statusUnresolved = 2;
    private static final int statusError = 3;
    private List<EventRequestSpec> eventRequestSpecs = Collections.synchronizedList(new ArrayList());

    EventRequestSpecList() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    boolean resolve(ClassPrepareEvent classPrepareEvent) {
        boolean bl = false;
        List<EventRequestSpec> list = this.eventRequestSpecs;
        synchronized (list) {
            for (EventRequestSpec eventRequestSpec : this.eventRequestSpecs) {
                if (eventRequestSpec.isResolved()) continue;
                try {
                    EventRequest eventRequest = eventRequestSpec.resolve(classPrepareEvent);
                    if (eventRequest == null) continue;
                    MessageOutput.println("Set deferred", eventRequestSpec.toString());
                } catch (Exception exception) {
                    MessageOutput.println("Unable to set deferred", new Object[]{eventRequestSpec.toString(), eventRequestSpec.errorMessageFor(exception)});
                    bl = true;
                }
            }
        }
        return !bl;
    }

    void resolveAll() {
        for (EventRequestSpec eventRequestSpec : this.eventRequestSpecs) {
            try {
                EventRequest eventRequest = eventRequestSpec.resolveEagerly();
                if (eventRequest == null) continue;
                MessageOutput.println("Set deferred", eventRequestSpec.toString());
            } catch (Exception exception) {}
        }
    }

    boolean addEagerlyResolve(EventRequestSpec eventRequestSpec) {
        try {
            this.eventRequestSpecs.add(eventRequestSpec);
            EventRequest eventRequest = eventRequestSpec.resolveEagerly();
            if (eventRequest != null) {
                MessageOutput.println("Set", eventRequestSpec.toString());
            }
            return true;
        } catch (Exception exception) {
            MessageOutput.println("Unable to set", new Object[]{eventRequestSpec.toString(), eventRequestSpec.errorMessageFor(exception)});
            return false;
        }
    }

    BreakpointSpec createBreakpoint(String string, int n) throws ClassNotFoundException {
        PatternReferenceTypeSpec patternReferenceTypeSpec = new PatternReferenceTypeSpec(string);
        return new BreakpointSpec(patternReferenceTypeSpec, n);
    }

    BreakpointSpec createBreakpoint(String string, String string2, List<String> list) throws MalformedMemberNameException, ClassNotFoundException {
        PatternReferenceTypeSpec patternReferenceTypeSpec = new PatternReferenceTypeSpec(string);
        return new BreakpointSpec(patternReferenceTypeSpec, string2, list);
    }

    EventRequestSpec createExceptionCatch(String string, boolean bl, boolean bl2) throws ClassNotFoundException {
        PatternReferenceTypeSpec patternReferenceTypeSpec = new PatternReferenceTypeSpec(string);
        return new ExceptionSpec(patternReferenceTypeSpec, bl, bl2);
    }

    WatchpointSpec createAccessWatchpoint(String string, String string2) throws MalformedMemberNameException, ClassNotFoundException {
        PatternReferenceTypeSpec patternReferenceTypeSpec = new PatternReferenceTypeSpec(string);
        return new AccessWatchpointSpec(patternReferenceTypeSpec, string2);
    }

    WatchpointSpec createModificationWatchpoint(String string, String string2) throws MalformedMemberNameException, ClassNotFoundException {
        PatternReferenceTypeSpec patternReferenceTypeSpec = new PatternReferenceTypeSpec(string);
        return new ModificationWatchpointSpec(patternReferenceTypeSpec, string2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    boolean delete(EventRequestSpec eventRequestSpec) {
        List<EventRequestSpec> list = this.eventRequestSpecs;
        synchronized (list) {
            int n = this.eventRequestSpecs.indexOf(eventRequestSpec);
            if (n != -1) {
                EventRequestSpec eventRequestSpec2 = this.eventRequestSpecs.get(n);
                eventRequestSpec2.remove();
                this.eventRequestSpecs.remove(n);
                return true;
            }
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    List<EventRequestSpec> eventRequestSpecs() {
        List<EventRequestSpec> list = this.eventRequestSpecs;
        synchronized (list) {
            return new ArrayList<EventRequestSpec>(this.eventRequestSpecs);
        }
    }
}

