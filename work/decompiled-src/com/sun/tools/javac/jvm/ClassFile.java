/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.jvm;

import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.Types;
import com.sun.tools.javac.util.Name;

public class ClassFile {
    public static final int JAVA_MAGIC = -889275714;
    public static final int CONSTANT_Utf8 = 1;
    public static final int CONSTANT_Unicode = 2;
    public static final int CONSTANT_Integer = 3;
    public static final int CONSTANT_Float = 4;
    public static final int CONSTANT_Long = 5;
    public static final int CONSTANT_Double = 6;
    public static final int CONSTANT_Class = 7;
    public static final int CONSTANT_String = 8;
    public static final int CONSTANT_Fieldref = 9;
    public static final int CONSTANT_Methodref = 10;
    public static final int CONSTANT_InterfaceMethodref = 11;
    public static final int CONSTANT_NameandType = 12;
    public static final int CONSTANT_MethodHandle = 15;
    public static final int CONSTANT_MethodType = 16;
    public static final int CONSTANT_InvokeDynamic = 18;
    public static final int REF_getField = 1;
    public static final int REF_getStatic = 2;
    public static final int REF_putField = 3;
    public static final int REF_putStatic = 4;
    public static final int REF_invokeVirtual = 5;
    public static final int REF_invokeStatic = 6;
    public static final int REF_invokeSpecial = 7;
    public static final int REF_newInvokeSpecial = 8;
    public static final int REF_invokeInterface = 9;
    public static final int MAX_PARAMETERS = 255;
    public static final int MAX_DIMENSIONS = 255;
    public static final int MAX_CODE = 65535;
    public static final int MAX_LOCALS = 65535;
    public static final int MAX_STACK = 65535;

    public static byte[] internalize(byte[] byArray, int n, int n2) {
        byte[] byArray2 = new byte[n2];
        for (int i = 0; i < n2; ++i) {
            int n3 = byArray[n + i];
            byArray2[i] = n3 == 47 ? 46 : n3;
        }
        return byArray2;
    }

    public static byte[] internalize(Name name) {
        return ClassFile.internalize(name.getByteArray(), name.getByteOffset(), name.getByteLength());
    }

    public static byte[] externalize(byte[] byArray, int n, int n2) {
        byte[] byArray2 = new byte[n2];
        for (int i = 0; i < n2; ++i) {
            int n3 = byArray[n + i];
            byArray2[i] = n3 == 46 ? 47 : n3;
        }
        return byArray2;
    }

    public static byte[] externalize(Name name) {
        return ClassFile.externalize(name.getByteArray(), name.getByteOffset(), name.getByteLength());
    }

    public static class NameAndType {
        Name name;
        Types.UniqueType uniqueType;
        Types types;

        NameAndType(Name name, Type type, Types types) {
            this.name = name;
            this.uniqueType = new Types.UniqueType(type, types);
            this.types = types;
        }

        void setType(Type type) {
            this.uniqueType = new Types.UniqueType(type, this.types);
        }

        public boolean equals(Object object) {
            return object instanceof NameAndType && this.name == ((NameAndType)object).name && this.uniqueType.equals(((NameAndType)object).uniqueType);
        }

        public int hashCode() {
            return this.name.hashCode() * this.uniqueType.hashCode();
        }
    }

    public static enum Version {
        V45_3(45, 3),
        V49(49, 0),
        V50(50, 0),
        V51(51, 0),
        V52(52, 0);

        public final int major;
        public final int minor;

        private Version(int n2, int n3) {
            this.major = n2;
            this.minor = n3;
        }
    }
}

