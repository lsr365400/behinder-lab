/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.ObjectReference;
import com.sun.jdi.ThreadReference;
import java.util.List;
import jdk.Exported;

@Exported
public interface ThreadGroupReference
extends ObjectReference {
    public String name();

    public ThreadGroupReference parent();

    public void suspend();

    public void resume();

    public List<ThreadReference> threads();

    public List<ThreadGroupReference> threadGroups();
}

