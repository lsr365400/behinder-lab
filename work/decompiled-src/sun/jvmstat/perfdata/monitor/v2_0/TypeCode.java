/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor.v2_0;

public class TypeCode {
    private final String name;
    private final char value;
    public static final TypeCode BOOLEAN = new TypeCode("boolean", 'Z');
    public static final TypeCode CHAR = new TypeCode("char", 'C');
    public static final TypeCode FLOAT = new TypeCode("float", 'F');
    public static final TypeCode DOUBLE = new TypeCode("double", 'D');
    public static final TypeCode BYTE = new TypeCode("byte", 'B');
    public static final TypeCode SHORT = new TypeCode("short", 'S');
    public static final TypeCode INT = new TypeCode("int", 'I');
    public static final TypeCode LONG = new TypeCode("long", 'J');
    public static final TypeCode OBJECT = new TypeCode("object", 'L');
    public static final TypeCode ARRAY = new TypeCode("array", '[');
    public static final TypeCode VOID = new TypeCode("void", 'V');
    private static TypeCode[] basicTypes = new TypeCode[]{LONG, BYTE, BOOLEAN, CHAR, FLOAT, DOUBLE, SHORT, INT, OBJECT, ARRAY, VOID};

    public String toString() {
        return this.name;
    }

    public int toChar() {
        return this.value;
    }

    public static TypeCode toTypeCode(char c) {
        for (int i = 0; i < basicTypes.length; ++i) {
            if (TypeCode.basicTypes[i].value != c) continue;
            return basicTypes[i];
        }
        throw new IllegalArgumentException();
    }

    public static TypeCode toTypeCode(byte by) {
        return TypeCode.toTypeCode((char)by);
    }

    private TypeCode(String string, char c) {
        this.name = string;
        this.value = c;
    }
}

