/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.code;

import com.sun.source.tree.Tree;
import javax.lang.model.type.TypeKind;

public enum TypeTag {
    BYTE(1, 125, true),
    CHAR(2, 122, true),
    SHORT(4, 124, true),
    LONG(16, 112, true),
    FLOAT(32, 96, true),
    INT(8, 120, true),
    DOUBLE(64, 64, true),
    BOOLEAN(0, 0, true),
    VOID,
    CLASS,
    ARRAY,
    METHOD,
    PACKAGE,
    TYPEVAR,
    WILDCARD,
    FORALL,
    DEFERRED,
    BOT,
    NONE,
    ERROR,
    UNKNOWN,
    UNDETVAR,
    UNINITIALIZED_THIS,
    UNINITIALIZED_OBJECT;

    final int superClasses;
    final int numericClass;
    final boolean isPrimitive;

    private TypeTag() {
        this(0, 0, false);
    }

    private TypeTag(int n2, int n3, boolean bl) {
        this.superClasses = n3;
        this.numericClass = n2;
        this.isPrimitive = bl;
    }

    public boolean isStrictSubRangeOf(TypeTag typeTag) {
        return (this.superClasses & typeTag.numericClass) != 0 && this != typeTag;
    }

    public boolean isSubRangeOf(TypeTag typeTag) {
        return (this.superClasses & typeTag.numericClass) != 0;
    }

    public static int getTypeTagCount() {
        return UNDETVAR.ordinal() + 1;
    }

    public Tree.Kind getKindLiteral() {
        switch (this) {
            case INT: {
                return Tree.Kind.INT_LITERAL;
            }
            case LONG: {
                return Tree.Kind.LONG_LITERAL;
            }
            case FLOAT: {
                return Tree.Kind.FLOAT_LITERAL;
            }
            case DOUBLE: {
                return Tree.Kind.DOUBLE_LITERAL;
            }
            case BOOLEAN: {
                return Tree.Kind.BOOLEAN_LITERAL;
            }
            case CHAR: {
                return Tree.Kind.CHAR_LITERAL;
            }
            case CLASS: {
                return Tree.Kind.STRING_LITERAL;
            }
            case BOT: {
                return Tree.Kind.NULL_LITERAL;
            }
        }
        throw new AssertionError((Object)("unknown literal kind " + (Object)((Object)this)));
    }

    public TypeKind getPrimitiveTypeKind() {
        switch (this) {
            case BOOLEAN: {
                return TypeKind.BOOLEAN;
            }
            case BYTE: {
                return TypeKind.BYTE;
            }
            case SHORT: {
                return TypeKind.SHORT;
            }
            case INT: {
                return TypeKind.INT;
            }
            case LONG: {
                return TypeKind.LONG;
            }
            case CHAR: {
                return TypeKind.CHAR;
            }
            case FLOAT: {
                return TypeKind.FLOAT;
            }
            case DOUBLE: {
                return TypeKind.DOUBLE;
            }
            case VOID: {
                return TypeKind.VOID;
            }
        }
        throw new AssertionError((Object)("unknown primitive type " + (Object)((Object)this)));
    }

    public static class NumericClasses {
        public static final int BYTE_CLASS = 1;
        public static final int CHAR_CLASS = 2;
        public static final int SHORT_CLASS = 4;
        public static final int INT_CLASS = 8;
        public static final int LONG_CLASS = 16;
        public static final int FLOAT_CLASS = 32;
        public static final int DOUBLE_CLASS = 64;
        static final int BYTE_SUPERCLASSES = 125;
        static final int CHAR_SUPERCLASSES = 122;
        static final int SHORT_SUPERCLASSES = 124;
        static final int INT_SUPERCLASSES = 120;
        static final int LONG_SUPERCLASSES = 112;
        static final int FLOAT_SUPERCLASSES = 96;
    }
}

