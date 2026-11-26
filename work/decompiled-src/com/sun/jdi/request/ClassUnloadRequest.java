/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.request;

import com.sun.jdi.request.EventRequest;
import jdk.Exported;

@Exported
public interface ClassUnloadRequest
extends EventRequest {
    public void addClassFilter(String var1);

    public void addClassExclusionFilter(String var1);
}

