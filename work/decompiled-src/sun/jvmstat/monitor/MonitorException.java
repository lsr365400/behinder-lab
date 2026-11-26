/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.monitor;

public class MonitorException
extends Exception {
    public MonitorException() {
    }

    public MonitorException(String string) {
        super(string);
    }

    public MonitorException(String string, Throwable throwable) {
        super(string, throwable);
    }

    public MonitorException(Throwable throwable) {
        super(throwable);
    }
}

