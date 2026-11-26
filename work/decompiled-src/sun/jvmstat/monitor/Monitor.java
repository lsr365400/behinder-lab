/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.monitor;

import sun.jvmstat.monitor.Units;
import sun.jvmstat.monitor.Variability;

public interface Monitor {
    public String getName();

    public String getBaseName();

    public Units getUnits();

    public Variability getVariability();

    public boolean isVector();

    public int getVectorLength();

    public boolean isSupported();

    public Object getValue();
}

