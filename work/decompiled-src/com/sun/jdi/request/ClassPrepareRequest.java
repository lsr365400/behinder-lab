/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.request;

import com.sun.jdi.ReferenceType;
import com.sun.jdi.request.EventRequest;
import jdk.Exported;

@Exported
public interface ClassPrepareRequest
extends EventRequest {
    public void addClassFilter(ReferenceType var1);

    public void addClassFilter(String var1);

    public void addClassExclusionFilter(String var1);

    public void addSourceNameFilter(String var1);
}

