/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.event;

import com.sun.jdi.Mirror;
import com.sun.jdi.request.EventRequest;
import jdk.Exported;

@Exported
public interface Event
extends Mirror {
    public EventRequest request();
}

