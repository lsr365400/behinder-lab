/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

public class AppletThreadGroup
extends ThreadGroup {
    public AppletThreadGroup(String string) {
        this(Thread.currentThread().getThreadGroup(), string);
    }

    public AppletThreadGroup(ThreadGroup threadGroup, String string) {
        super(threadGroup, string);
        this.setMaxPriority(4);
    }
}

