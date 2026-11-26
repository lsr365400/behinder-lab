/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.request;

import com.sun.jdi.Mirror;
import jdk.Exported;

@Exported
public interface EventRequest
extends Mirror {
    public static final int SUSPEND_NONE = 0;
    public static final int SUSPEND_EVENT_THREAD = 1;
    public static final int SUSPEND_ALL = 2;

    public boolean isEnabled();

    public void setEnabled(boolean var1);

    public void enable();

    public void disable();

    public void addCountFilter(int var1);

    public void setSuspendPolicy(int var1);

    public int suspendPolicy();

    public void putProperty(Object var1, Object var2);

    public Object getProperty(Object var1);
}

