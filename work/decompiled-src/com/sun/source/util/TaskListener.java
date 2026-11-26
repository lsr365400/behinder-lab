/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.util;

import com.sun.source.util.TaskEvent;
import jdk.Exported;

@Exported
public interface TaskListener {
    public void started(TaskEvent var1);

    public void finished(TaskEvent var1);
}

