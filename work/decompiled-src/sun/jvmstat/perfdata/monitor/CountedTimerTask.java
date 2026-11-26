/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor;

import java.util.TimerTask;

public class CountedTimerTask
extends TimerTask {
    volatile long executionCount;

    public long executionCount() {
        return this.executionCount;
    }

    @Override
    public void run() {
        ++this.executionCount;
    }
}

