/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.jstat;

import sun.jvmstat.monitor.MonitorException;

public interface OutputFormatter {
    public String getHeader() throws MonitorException;

    public String getRow() throws MonitorException;
}

