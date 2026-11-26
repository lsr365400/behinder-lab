/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.monitor;

import java.io.Serializable;

public class Variability
implements Serializable {
    private static final int NATTRIBUTES = 4;
    private static Variability[] map = new Variability[4];
    private String name;
    private int value;
    public static final Variability INVALID = new Variability("Invalid", 0);
    public static final Variability CONSTANT = new Variability("Constant", 1);
    public static final Variability MONOTONIC = new Variability("Monotonic", 2);
    public static final Variability VARIABLE = new Variability("Variable", 3);
    private static final long serialVersionUID = 6992337162326171013L;

    public String toString() {
        return this.name;
    }

    public int intValue() {
        return this.value;
    }

    public static Variability toVariability(int n) {
        if (n < 0 || n >= map.length || map[n] == null) {
            return INVALID;
        }
        return map[n];
    }

    private Variability(String string, int n) {
        this.name = string;
        this.value = n;
        Variability.map[n] = this;
    }
}

