/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.runtime.async;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class BackgroundExecutor {
    private static ExecutorService instance;
    private static ScheduledExecutorService timerInstance;

    private BackgroundExecutor() {
    }

    public static synchronized ExecutorService getExecutor() {
        if (instance == null) {
            instance = Executors.newCachedThreadPool(runnable2 -> {
                Thread thread2 = new Thread(runnable2);
                thread2.setPriority(1);
                return thread2;
            });
            ((ThreadPoolExecutor)instance).setKeepAliveTime(1L, TimeUnit.SECONDS);
        }
        return instance;
    }

    public static synchronized ScheduledExecutorService getTimer() {
        if (timerInstance == null) {
            timerInstance = new ScheduledThreadPoolExecutor(1, runnable2 -> {
                Thread thread2 = new Thread(runnable2);
                thread2.setDaemon(true);
                return thread2;
            });
        }
        return timerInstance;
    }

    private static synchronized void shutdown() {
        if (instance != null) {
            instance.shutdown();
            instance = null;
        }
        if (timerInstance != null) {
            timerInstance.shutdown();
            timerInstance = null;
        }
    }
}

