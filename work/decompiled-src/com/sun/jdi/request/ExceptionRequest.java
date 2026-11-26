/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.request;

import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.request.EventRequest;
import jdk.Exported;

@Exported
public interface ExceptionRequest
extends EventRequest {
    public ReferenceType exception();

    public boolean notifyCaught();

    public boolean notifyUncaught();

    public void addThreadFilter(ThreadReference var1);

    public void addClassFilter(ReferenceType var1);

    public void addClassFilter(String var1);

    public void addClassExclusionFilter(String var1);

    public void addInstanceFilter(ObjectReference var1);
}

