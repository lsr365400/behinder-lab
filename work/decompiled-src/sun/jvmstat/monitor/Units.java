/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.monitor;

import java.io.Serializable;

public class Units
implements Serializable {
    private static final int NUNITS = 8;
    private static Units[] map = new Units[8];
    private final String name;
    private final int value;
    public static final Units INVALID = new Units("Invalid", 0);
    public static final Units NONE = new Units("None", 1);
    public static final Units BYTES = new Units("Bytes", 2);
    public static final Units TICKS = new Units("Ticks", 3);
    public static final Units EVENTS = new Units("Events", 4);
    public static final Units STRING = new Units("String", 5);
    public static final Units HERTZ = new Units("Hertz", 6);
    private static final long serialVersionUID = 6992337162326171013L;

    public String toString() {
        return this.name;
    }

    public int intValue() {
        return this.value;
    }

    public static Units toUnits(int n) {
        if (n < 0 || n >= map.length || map[n] == null) {
            return INVALID;
        }
        return map[n];
    }

    private Units(String string, int n) {
        this.name = string;
        this.value = n;
        Units.map[n] = this;
    }
}

