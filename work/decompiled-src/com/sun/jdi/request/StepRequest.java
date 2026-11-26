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
public interface StepRequest
extends EventRequest {
    public static final int STEP_INTO = 1;
    public static final int STEP_OVER = 2;
    public static final int STEP_OUT = 3;
    public static final int STEP_MIN = -1;
    public static final int STEP_LINE = -2;

    public ThreadReference thread();

    public int size();

    public int depth();

    public void addClassFilter(ReferenceType var1);

    public void addClassFilter(String var1);

    public void addClassExclusionFilter(String var1);

    public void addInstanceFilter(ObjectReference var1);
}

