/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.comp;

import com.sun.tools.javac.code.Symtab;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.TypeTag;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.List;

strictfp class ConstFold {
    protected static final Context.Key<ConstFold> constFoldKey = new Context.Key();
    private Symtab syms;
    static final Integer minusOne = -1;
    static final Integer zero = 0;
    static final Integer one = 1;

    public static ConstFold instance(Context context) {
        ConstFold constFold = context.get(constFoldKey);
        if (constFold == null) {
            constFold = new ConstFold(context);
        }
        return constFold;
    }

    private ConstFold(Context context) {
        context.put(constFoldKey, this);
        this.syms = Symtab.instance(context);
    }

    private static Integer b2i(boolean bl) {
        return bl ? one : zero;
    }

    private static int intValue(Object object) {
        return ((Number)object).intValue();
    }

    private static long longValue(Object object) {
        return ((Number)object).longValue();
    }

    private static float floatValue(Object object) {
        return ((Number)object).floatValue();
    }

    private static double doubleValue(Object object) {
        return ((Number)object).doubleValue();
    }

    Type fold(int n, List<Type> list) {
        int n2 = list.length();
        if (n2 == 1) {
            return this.fold1(n, (Type)list.head);
        }
        if (n2 == 2) {
            return this.fold2(n, (Type)list.head, (Type)list.tail.head);
        }
        throw new AssertionError();
    }

    Type fold1(int n, Type type) {
        try {
            Object object = type.constValue();
            switch (n) {
                case 0: {
                    return type;
                }
                case 116: {
                    return this.syms.intType.constType(-ConstFold.intValue(object));
                }
                case 130: {
                    return this.syms.intType.constType(~ConstFold.intValue(object));
                }
                case 257: {
                    return this.syms.booleanType.constType(ConstFold.b2i(ConstFold.intValue(object) == 0));
                }
                case 153: {
                    return this.syms.booleanType.constType(ConstFold.b2i(ConstFold.intValue(object) == 0));
                }
                case 154: {
                    return this.syms.booleanType.constType(ConstFold.b2i(ConstFold.intValue(object) != 0));
                }
                case 155: {
                    return this.syms.booleanType.constType(ConstFold.b2i(ConstFold.intValue(object) < 0));
                }
                case 157: {
                    return this.syms.booleanType.constType(ConstFold.b2i(ConstFold.intValue(object) > 0));
                }
                case 158: {
                    return this.syms.booleanType.constType(ConstFold.b2i(ConstFold.intValue(object) <= 0));
                }
                case 156: {
                    return this.syms.booleanType.constType(ConstFold.b2i(ConstFold.intValue(object) >= 0));
                }
                case 117: {
                    return this.syms.longType.constType(new Long(-ConstFold.longValue(object)));
                }
                case 131: {
                    return this.syms.longType.constType(new Long(ConstFold.longValue(object) ^ 0xFFFFFFFFFFFFFFFFL));
                }
                case 118: {
                    return this.syms.floatType.constType(new Float(-ConstFold.floatValue(object)));
                }
                case 119: {
                    return this.syms.doubleType.constType(new Double(-ConstFold.doubleValue(object)));
                }
            }
            return null;
        } catch (ArithmeticException arithmeticException) {
            return null;
        }
    }

    Type fold2(int n, Type type, Type type2) {
        try {
            if (n > 511) {
                Type type3 = this.fold2(n >> 9, type, type2);
                return type3.constValue() == null ? type3 : this.fold1(n & 0x1FF, type3);
            }
            Object object = type.constValue();
            Object object2 = type2.constValue();
            switch (n) {
                case 96: {
                    return this.syms.intType.constType(ConstFold.intValue(object) + ConstFold.intValue(object2));
                }
                case 100: {
                    return this.syms.intType.constType(ConstFold.intValue(object) - ConstFold.intValue(object2));
                }
                case 104: {
                    return this.syms.intType.constType(ConstFold.intValue(object) * ConstFold.intValue(object2));
                }
                case 108: {
                    return this.syms.intType.constType(ConstFold.intValue(object) / ConstFold.intValue(object2));
                }
                case 112: {
                    return this.syms.intType.constType(ConstFold.intValue(object) % ConstFold.intValue(object2));
                }
                case 126: {
                    return (type.hasTag(TypeTag.BOOLEAN) ? this.syms.booleanType : this.syms.intType).constType(ConstFold.intValue(object) & ConstFold.intValue(object2));
                }
                case 258: {
                    return this.syms.booleanType.constType(ConstFold.b2i((ConstFold.intValue(object) & ConstFold.intValue(object2)) != 0));
                }
                case 128: {
                    return (type.hasTag(TypeTag.BOOLEAN) ? this.syms.booleanType : this.syms.intType).constType(ConstFold.intValue(object) | ConstFold.intValue(object2));
                }
                case 259: {
                    return this.syms.booleanType.constType(ConstFold.b2i((ConstFold.intValue(object) | ConstFold.intValue(object2)) != 0));
                }
                case 130: {
                    return (type.hasTag(TypeTag.BOOLEAN) ? this.syms.booleanType : this.syms.intType).constType(ConstFold.intValue(object) ^ ConstFold.intValue(object2));
                }
                case 120: 
                case 270: {
                    return this.syms.intType.constType(ConstFold.intValue(object) << ConstFold.intValue(object2));
                }
                case 122: 
                case 272: {
                    return this.syms.intType.constType(ConstFold.intValue(object) >> ConstFold.intValue(object2));
                }
                case 124: 
                case 274: {
                    return this.syms.intType.constType(ConstFold.intValue(object) >>> ConstFold.intValue(object2));
                }
                case 159: {
                    return this.syms.booleanType.constType(ConstFold.b2i(ConstFold.intValue(object) == ConstFold.intValue(object2)));
                }
                case 160: {
                    return this.syms.booleanType.constType(ConstFold.b2i(ConstFold.intValue(object) != ConstFold.intValue(object2)));
                }
                case 161: {
                    return this.syms.booleanType.constType(ConstFold.b2i(ConstFold.intValue(object) < ConstFold.intValue(object2)));
                }
                case 163: {
                    return this.syms.booleanType.constType(ConstFold.b2i(ConstFold.intValue(object) > ConstFold.intValue(object2)));
                }
                case 164: {
                    return this.syms.booleanType.constType(ConstFold.b2i(ConstFold.intValue(object) <= ConstFold.intValue(object2)));
                }
                case 162: {
                    return this.syms.booleanType.constType(ConstFold.b2i(ConstFold.intValue(object) >= ConstFold.intValue(object2)));
                }
                case 97: {
                    return this.syms.longType.constType(new Long(ConstFold.longValue(object) + ConstFold.longValue(object2)));
                }
                case 101: {
                    return this.syms.longType.constType(new Long(ConstFold.longValue(object) - ConstFold.longValue(object2)));
                }
                case 105: {
                    return this.syms.longType.constType(new Long(ConstFold.longValue(object) * ConstFold.longValue(object2)));
                }
                case 109: {
                    return this.syms.longType.constType(new Long(ConstFold.longValue(object) / ConstFold.longValue(object2)));
                }
                case 113: {
                    return this.syms.longType.constType(new Long(ConstFold.longValue(object) % ConstFold.longValue(object2)));
                }
                case 127: {
                    return this.syms.longType.constType(new Long(ConstFold.longValue(object) & ConstFold.longValue(object2)));
                }
                case 129: {
                    return this.syms.longType.constType(new Long(ConstFold.longValue(object) | ConstFold.longValue(object2)));
                }
                case 131: {
                    return this.syms.longType.constType(new Long(ConstFold.longValue(object) ^ ConstFold.longValue(object2)));
                }
                case 121: 
                case 271: {
                    return this.syms.longType.constType(new Long(ConstFold.longValue(object) << ConstFold.intValue(object2)));
                }
                case 123: 
                case 273: {
                    return this.syms.longType.constType(new Long(ConstFold.longValue(object) >> ConstFold.intValue(object2)));
                }
                case 125: {
                    return this.syms.longType.constType(new Long(ConstFold.longValue(object) >>> ConstFold.intValue(object2)));
                }
                case 148: {
                    if (ConstFold.longValue(object) < ConstFold.longValue(object2)) {
                        return this.syms.intType.constType(minusOne);
                    }
                    if (ConstFold.longValue(object) > ConstFold.longValue(object2)) {
                        return this.syms.intType.constType(one);
                    }
                    return this.syms.intType.constType(zero);
                }
                case 98: {
                    return this.syms.floatType.constType(new Float(ConstFold.floatValue(object) + ConstFold.floatValue(object2)));
                }
                case 102: {
                    return this.syms.floatType.constType(new Float(ConstFold.floatValue(object) - ConstFold.floatValue(object2)));
                }
                case 106: {
                    return this.syms.floatType.constType(new Float(ConstFold.floatValue(object) * ConstFold.floatValue(object2)));
                }
                case 110: {
                    return this.syms.floatType.constType(new Float(ConstFold.floatValue(object) / ConstFold.floatValue(object2)));
                }
                case 114: {
                    return this.syms.floatType.constType(new Float(ConstFold.floatValue(object) % ConstFold.floatValue(object2)));
                }
                case 149: 
                case 150: {
                    if (ConstFold.floatValue(object) < ConstFold.floatValue(object2)) {
                        return this.syms.intType.constType(minusOne);
                    }
                    if (ConstFold.floatValue(object) > ConstFold.floatValue(object2)) {
                        return this.syms.intType.constType(one);
                    }
                    if (ConstFold.floatValue(object) == ConstFold.floatValue(object2)) {
                        return this.syms.intType.constType(zero);
                    }
                    if (n == 150) {
                        return this.syms.intType.constType(one);
                    }
                    return this.syms.intType.constType(minusOne);
                }
                case 99: {
                    return this.syms.doubleType.constType(new Double(ConstFold.doubleValue(object) + ConstFold.doubleValue(object2)));
                }
                case 103: {
                    return this.syms.doubleType.constType(new Double(ConstFold.doubleValue(object) - ConstFold.doubleValue(object2)));
                }
                case 107: {
                    return this.syms.doubleType.constType(new Double(ConstFold.doubleValue(object) * ConstFold.doubleValue(object2)));
                }
                case 111: {
                    return this.syms.doubleType.constType(new Double(ConstFold.doubleValue(object) / ConstFold.doubleValue(object2)));
                }
                case 115: {
                    return this.syms.doubleType.constType(new Double(ConstFold.doubleValue(object) % ConstFold.doubleValue(object2)));
                }
                case 151: 
                case 152: {
                    if (ConstFold.doubleValue(object) < ConstFold.doubleValue(object2)) {
                        return this.syms.intType.constType(minusOne);
                    }
                    if (ConstFold.doubleValue(object) > ConstFold.doubleValue(object2)) {
                        return this.syms.intType.constType(one);
                    }
                    if (ConstFold.doubleValue(object) == ConstFold.doubleValue(object2)) {
                        return this.syms.intType.constType(zero);
                    }
                    if (n == 152) {
                        return this.syms.intType.constType(one);
                    }
                    return this.syms.intType.constType(minusOne);
                }
                case 165: {
                    return this.syms.booleanType.constType(ConstFold.b2i(object.equals(object2)));
                }
                case 166: {
                    return this.syms.booleanType.constType(ConstFold.b2i(!object.equals(object2)));
                }
                case 256: {
                    return this.syms.stringType.constType(type.stringValue() + type2.stringValue());
                }
            }
            return null;
        } catch (ArithmeticException arithmeticException) {
            return null;
        }
    }

    Type coerce(Type type, Type type2) {
        if (type.tsym.type == type2.tsym.type) {
            return type;
        }
        if (type.isNumeric()) {
            Object object = type.constValue();
            switch (type2.getTag()) {
                case BYTE: {
                    return this.syms.byteType.constType(0 + (byte)ConstFold.intValue(object));
                }
                case CHAR: {
                    return this.syms.charType.constType('\u0000' + (char)ConstFold.intValue(object));
                }
                case SHORT: {
                    return this.syms.shortType.constType(0 + (short)ConstFold.intValue(object));
                }
                case INT: {
                    return this.syms.intType.constType(ConstFold.intValue(object));
                }
                case LONG: {
                    return this.syms.longType.constType(ConstFold.longValue(object));
                }
                case FLOAT: {
                    return this.syms.floatType.constType(Float.valueOf(ConstFold.floatValue(object)));
                }
                case DOUBLE: {
                    return this.syms.doubleType.constType(ConstFold.doubleValue(object));
                }
            }
        }
        return type2;
    }
}

