/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.tools.jdi.ThreadAction;
import java.util.EventListener;

interface ThreadListener
extends EventListener {
    public boolean threadResumable(ThreadAction var1);
}

