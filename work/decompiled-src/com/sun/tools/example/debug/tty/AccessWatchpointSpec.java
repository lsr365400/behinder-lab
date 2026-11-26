/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.example.debug.tty;

import com.sun.jdi.Field;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.request.AccessWatchpointRequest;
import com.sun.jdi.request.EventRequest;
import com.sun.jdi.request.EventRequestManager;
import com.sun.tools.example.debug.tty.MalformedMemberNameException;
import com.sun.tools.example.debug.tty.MessageOutput;
import com.sun.tools.example.debug.tty.ReferenceTypeSpec;
import com.sun.tools.example.debug.tty.WatchpointSpec;

class AccessWatchpointSpec
extends WatchpointSpec {
    AccessWatchpointSpec(ReferenceTypeSpec referenceTypeSpec, String string) throws MalformedMemberNameException {
        super(referenceTypeSpec, string);
    }

    @Override
    EventRequest resolveEventRequest(ReferenceType referenceType) throws NoSuchFieldException {
        Field field = referenceType.fieldByName(this.fieldId);
        EventRequestManager eventRequestManager = referenceType.virtualMachine().eventRequestManager();
        AccessWatchpointRequest accessWatchpointRequest = eventRequestManager.createAccessWatchpointRequest(field);
        accessWatchpointRequest.setSuspendPolicy(this.suspendPolicy);
        accessWatchpointRequest.enable();
        return accessWatchpointRequest;
    }

    public String toString() {
        return MessageOutput.format("watch accesses of", new Object[]{this.refSpec.toString(), this.fieldId});
    }
}

