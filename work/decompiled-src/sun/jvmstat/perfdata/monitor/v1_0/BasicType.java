/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor.v1_0;

public class BasicType {
    private final String name;
    private final int value;
    public static final BasicType BOOLEAN = new BasicType("boolean", 4);
    public static final BasicType CHAR = new BasicType("char", 5);
    public static final BasicType FLOAT = new BasicType("float", 6);
    public static final BasicType DOUBLE = new BasicType("double", 7);
    public static final BasicType BYTE = new BasicType("byte", 8);
    public static final BasicType SHORT = new BasicType("short", 9);
    public static final BasicType INT = new BasicType("int", 10);
    public static final BasicType LONG = new BasicType("long", 11);
    public static final BasicType OBJECT = new BasicType("object", 12);
    public static final BasicType ARRAY = new BasicType("array", 13);
    public static final BasicType VOID = new BasicType("void", 14);
    public static final BasicType ADDRESS = new BasicType("address", 15);
    public static final BasicType ILLEGAL = new BasicType("illegal", 99);
    private static BasicType[] basicTypes = new BasicType[]{BOOLEAN, CHAR, FLOAT, DOUBLE, BYTE, SHORT, INT, LONG, OBJECT, ARRAY, VOID, ADDRESS, ILLEGAL};

    public String toString() {
        return this.name;
    }

    public int intValue() {
        return this.value;
    }

    public static BasicType toBasicType(int n) {
        for (int i = 0; i < basicTypes.length; ++i) {
            if (basicTypes[i].intValue() != i) continue;
            return basicTypes[i];
        }
        return ILLEGAL;
    }

    private BasicType(String string, int n) {
        this.name = string;
        this.value = n;
    }
}

