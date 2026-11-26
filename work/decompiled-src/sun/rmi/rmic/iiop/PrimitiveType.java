/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

import sun.rmi.rmic.iiop.ContextStack;
import sun.rmi.rmic.iiop.IDLNames;
import sun.rmi.rmic.iiop.Null;
import sun.rmi.rmic.iiop.Type;
import sun.tools.java.CompilerError;
import sun.tools.java.Identifier;

public class PrimitiveType
extends Type {
    public static PrimitiveType forPrimitive(sun.tools.java.Type type, ContextStack contextStack) {
        int n;
        if (contextStack.anyErrors()) {
            return null;
        }
        Type type2 = PrimitiveType.getType(type, contextStack);
        if (type2 != null) {
            if (!(type2 instanceof PrimitiveType)) {
                return null;
            }
            return (PrimitiveType)type2;
        }
        switch (type.getTypeCode()) {
            case 11: {
                n = 1;
                break;
            }
            case 0: {
                n = 2;
                break;
            }
            case 1: {
                n = 4;
                break;
            }
            case 2: {
                n = 8;
                break;
            }
            case 3: {
                n = 16;
                break;
            }
            case 4: {
                n = 32;
                break;
            }
            case 5: {
                n = 64;
                break;
            }
            case 6: {
                n = 128;
                break;
            }
            case 7: {
                n = 256;
                break;
            }
            default: {
                return null;
            }
        }
        PrimitiveType primitiveType = new PrimitiveType(contextStack, n);
        PrimitiveType.putType(type, (Type)primitiveType, contextStack);
        contextStack.push(primitiveType);
        contextStack.pop(true);
        return primitiveType;
    }

    @Override
    public String getSignature() {
        switch (this.getTypeCode()) {
            case 1: {
                return "V";
            }
            case 2: {
                return "Z";
            }
            case 4: {
                return "B";
            }
            case 8: {
                return "C";
            }
            case 16: {
                return "S";
            }
            case 32: {
                return "I";
            }
            case 64: {
                return "J";
            }
            case 128: {
                return "F";
            }
            case 256: {
                return "D";
            }
        }
        return null;
    }

    @Override
    public String getTypeDescription() {
        return "Primitive";
    }

    @Override
    public String getQualifiedIDLName(boolean bl) {
        return super.getQualifiedIDLName(false);
    }

    @Override
    protected Class loadClass() {
        switch (this.getTypeCode()) {
            case 1: {
                return Null.class;
            }
            case 2: {
                return Boolean.TYPE;
            }
            case 4: {
                return Byte.TYPE;
            }
            case 8: {
                return Character.TYPE;
            }
            case 16: {
                return Short.TYPE;
            }
            case 32: {
                return Integer.TYPE;
            }
            case 64: {
                return Long.TYPE;
            }
            case 128: {
                return Float.TYPE;
            }
            case 256: {
                return Double.TYPE;
            }
        }
        throw new CompilerError("Not a primitive type");
    }

    private PrimitiveType(ContextStack contextStack, int n) {
        super(contextStack, n | 0x1000000);
        String string = IDLNames.getTypeName(n, false);
        Identifier identifier = null;
        switch (n) {
            case 1: {
                identifier = idVoid;
                break;
            }
            case 2: {
                identifier = idBoolean;
                break;
            }
            case 4: {
                identifier = idByte;
                break;
            }
            case 8: {
                identifier = idChar;
                break;
            }
            case 16: {
                identifier = idShort;
                break;
            }
            case 32: {
                identifier = idInt;
                break;
            }
            case 64: {
                identifier = idLong;
                break;
            }
            case 128: {
                identifier = idFloat;
                break;
            }
            case 256: {
                identifier = idDouble;
                break;
            }
            default: {
                throw new CompilerError("Not a primitive type");
            }
        }
        this.setNames(identifier, null, string);
        this.setRepositoryID();
    }
}

