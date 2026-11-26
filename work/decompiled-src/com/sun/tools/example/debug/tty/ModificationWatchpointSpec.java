/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.example.debug.tty;

import com.sun.jdi.Field;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.request.EventRequest;
import com.sun.jdi.request.EventRequestManager;
import com.sun.jdi.request.ModificationWatchpointRequest;
import com.sun.tools.example.debug.tty.MalformedMemberNameException;
import com.sun.tools.example.debug.tty.MessageOutput;
import com.sun.tools.example.debug.tty.ReferenceTypeSpec;
import com.sun.tools.example.debug.tty.WatchpointSpec;

class ModificationWatchpointSpec
extends WatchpointSpec {
    ModificationWatchpointSpec(ReferenceTypeSpec referenceTypeSpec, String string) throws MalformedMemberNameException {
        super(referenceTypeSpec, string);
    }

    @Override
    EventRequest resolveEventRequest(ReferenceType referenceType) throws NoSuchFieldException {
        Field field = referenceType.fieldByName(this.fieldId);
        EventRequestManager eventRequestManager = referenceType.virtualMachine().eventRequestManager();
        ModificationWatchpointRequest modificationWatchpointRequest = eventRequestManager.createModificationWatchpointRequest(field);
        modificationWatchpointRequest.setSuspendPolicy(this.suspendPolicy);
        modificationWatchpointRequest.enable();
        return modificationWatchpointRequest;
    }

    public String toString() {
        return MessageOutput.format("watch modification of", new Object[]{this.refSpec.toString(), this.fieldId});
    }
}

