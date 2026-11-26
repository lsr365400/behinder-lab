/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.jstat;

import sun.jvmstat.monitor.MonitorException;

interface Closure {
    public void visit(Object var1, boolean var2) throws MonitorException;
}

