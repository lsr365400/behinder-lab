/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.request;

import com.sun.jdi.Locatable;
import com.sun.jdi.Location;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.request.EventRequest;
import jdk.Exported;

@Exported
public interface BreakpointRequest
extends EventRequest,
Locatable {
    @Override
    public Location location();

    public void addThreadFilter(ThreadReference var1);

    public void addInstanceFilter(ObjectReference var1);
}

