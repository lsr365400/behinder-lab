/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.example.debug.tty;

import com.sun.tools.example.debug.tty.EventRequestSpec;
import com.sun.tools.example.debug.tty.MalformedMemberNameException;
import com.sun.tools.example.debug.tty.MessageOutput;
import com.sun.tools.example.debug.tty.ReferenceTypeSpec;

abstract class WatchpointSpec
extends EventRequestSpec {
    final String fieldId;

    WatchpointSpec(ReferenceTypeSpec referenceTypeSpec, String string) throws MalformedMemberNameException {
        super(referenceTypeSpec);
        this.fieldId = string;
        if (!this.isJavaIdentifier(string)) {
            throw new MalformedMemberNameException(string);
        }
    }

    public int hashCode() {
        return this.refSpec.hashCode() + this.fieldId.hashCode() + this.getClass().hashCode();
    }

    public boolean equals(Object object) {
        if (object instanceof WatchpointSpec) {
            WatchpointSpec watchpointSpec = (WatchpointSpec)object;
            return this.fieldId.equals(watchpointSpec.fieldId) && this.refSpec.equals(watchpointSpec.refSpec) && this.getClass().equals(watchpointSpec.getClass());
        }
        return false;
    }

    @Override
    String errorMessageFor(Exception exception) {
        if (exception instanceof NoSuchFieldException) {
            return MessageOutput.format("No field in", new Object[]{this.fieldId, this.refSpec.toString()});
        }
        return super.errorMessageFor(exception);
    }
}

