/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.request;

import com.sun.jdi.ThreadReference;
import com.sun.jdi.request.EventRequest;
import jdk.Exported;

@Exported
public interface ThreadDeathRequest
extends EventRequest {
    public void addThreadFilter(ThreadReference var1);
}

