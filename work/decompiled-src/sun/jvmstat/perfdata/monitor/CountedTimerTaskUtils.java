/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor;

import java.util.Timer;
import java.util.TimerTask;
import sun.jvmstat.perfdata.monitor.CountedTimerTask;

public class CountedTimerTaskUtils {
    private static final boolean DEBUG = false;

    public static void reschedule(Timer timer, CountedTimerTask countedTimerTask, CountedTimerTask countedTimerTask2, int n, int n2) {
        long l = System.currentTimeMillis();
        long l2 = countedTimerTask.scheduledExecutionTime();
        long l3 = l - l2;
        long l4 = 0L;
        if (countedTimerTask.executionCount() > 0L) {
            long l5 = (long)n2 - l3;
            l4 = l5 >= 0L ? l5 : 0L;
        }
        timer.schedule((TimerTask)countedTimerTask2, l4, (long)n2);
    }
}

