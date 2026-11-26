/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.jstat;

import java.util.List;
import sun.jvmstat.monitor.Monitor;
import sun.jvmstat.monitor.MonitorException;
import sun.jvmstat.monitor.StringMonitor;
import sun.tools.jstat.OutputFormatter;

public class RawOutputFormatter
implements OutputFormatter {
    private List logged;
    private String header;
    private boolean printStrings;

    public RawOutputFormatter(List list, boolean bl) {
        this.logged = list;
        this.printStrings = bl;
    }

    @Override
    public String getHeader() throws MonitorException {
        if (this.header == null) {
            StringBuilder stringBuilder = new StringBuilder();
            for (Monitor monitor2 : this.logged) {
                stringBuilder.append(monitor2.getName() + " ");
            }
            this.header = stringBuilder.toString();
        }
        return this.header;
    }

    @Override
    public String getRow() throws MonitorException {
        StringBuilder stringBuilder = new StringBuilder();
        int n = 0;
        for (Monitor monitor2 : this.logged) {
            if (n++ > 0) {
                stringBuilder.append(" ");
            }
            if (this.printStrings && monitor2 instanceof StringMonitor) {
                stringBuilder.append("\"").append(monitor2.getValue()).append("\"");
                continue;
            }
            stringBuilder.append(monitor2.getValue());
        }
        return stringBuilder.toString();
    }
}

