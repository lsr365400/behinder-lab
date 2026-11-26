/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.code;

import com.sun.source.tree.MemberReferenceTree;
import com.sun.tools.javac.api.Formattable;
import com.sun.tools.javac.api.Messages;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.TypeTag;
import java.util.EnumSet;
import java.util.Locale;

public class Kinds {
    public static final int NIL = 0;
    public static final int PCK = 1;
    public static final int TYP = 2;
    public static final int VAR = 4;
    public static final int VAL = 12;
    public static final int MTH = 16;
    public static final int POLY = 32;
    public static final int ERR = 63;
    public static final int AllKinds = 63;
    public static final int ERRONEOUS = 128;
    public static final int AMBIGUOUS = 129;
    public static final int HIDDEN = 130;
    public static final int STATICERR = 131;
    public static final int MISSING_ENCL = 132;
    public static final int ABSENT_VAR = 133;
    public static final int WRONG_MTHS = 134;
    public static final int WRONG_MTH = 135;
    public static final int ABSENT_MTH = 136;
    public static final int ABSENT_TYP = 137;
    public static final int WRONG_STATICNESS = 138;

    private Kinds() {
    }

    public static KindName kindName(int n) {
        switch (n) {
            case 1: {
                return KindName.PACKAGE;
            }
            case 2: {
                return KindName.CLASS;
            }
            case 4: {
                return KindName.VAR;
            }
            case 12: {
                return KindName.VAL;
            }
            case 16: {
                return KindName.METHOD;
            }
        }
        throw new AssertionError((Object)("Unexpected kind: " + n));
    }

    public static KindName kindName(MemberReferenceTree.ReferenceMode referenceMode) {
        switch (referenceMode) {
            case INVOKE: {
                return KindName.METHOD;
            }
            case NEW: {
                return KindName.CONSTRUCTOR;
            }
        }
        throw new AssertionError((Object)("Unexpected mode: " + (Object)((Object)referenceMode)));
    }

    public static KindName kindName(Symbol symbol) {
        switch (symbol.getKind()) {
            case PACKAGE: {
                return KindName.PACKAGE;
            }
            case ENUM: {
                return KindName.ENUM;
            }
            case ANNOTATION_TYPE: 
            case CLASS: {
                return KindName.CLASS;
            }
            case INTERFACE: {
                return KindName.INTERFACE;
            }
            case TYPE_PARAMETER: {
                return KindName.TYPEVAR;
            }
            case ENUM_CONSTANT: 
            case FIELD: 
            case PARAMETER: 
            case LOCAL_VARIABLE: 
            case EXCEPTION_PARAMETER: 
            case RESOURCE_VARIABLE: {
                return KindName.VAR;
            }
            case CONSTRUCTOR: {
                return KindName.CONSTRUCTOR;
            }
            case METHOD: {
                return KindName.METHOD;
            }
            case STATIC_INIT: {
                return KindName.STATIC_INIT;
            }
            case INSTANCE_INIT: {
                return KindName.INSTANCE_INIT;
            }
        }
        if (symbol.kind == 12) {
            return KindName.VAL;
        }
        throw new AssertionError((Object)("Unexpected kind: " + (Object)((Object)symbol.getKind())));
    }

    public static EnumSet<KindName> kindNames(int n) {
        EnumSet<KindName> enumSet = EnumSet.noneOf(KindName.class);
        if ((n & 0xC) != 0) {
            enumSet.add((n & 0xC) == 4 ? KindName.VAR : KindName.VAL);
        }
        if ((n & 0x10) != 0) {
            enumSet.add(KindName.METHOD);
        }
        if ((n & 2) != 0) {
            enumSet.add(KindName.CLASS);
        }
        if ((n & 1) != 0) {
            enumSet.add(KindName.PACKAGE);
        }
        return enumSet;
    }

    public static KindName typeKindName(Type type) {
        if (type.hasTag(TypeTag.TYPEVAR) || type.hasTag(TypeTag.CLASS) && (type.tsym.flags() & 0x1000000L) != 0L) {
            return KindName.BOUND;
        }
        if (type.hasTag(TypeTag.PACKAGE)) {
            return KindName.PACKAGE;
        }
        if ((type.tsym.flags_field & 0x2000L) != 0L) {
            return KindName.ANNOTATION;
        }
        if ((type.tsym.flags_field & 0x200L) != 0L) {
            return KindName.INTERFACE;
        }
        return KindName.CLASS;
    }

    public static KindName absentKind(int n) {
        switch (n) {
            case 133: {
                return KindName.VAR;
            }
            case 134: 
            case 135: 
            case 136: 
            case 138: {
                return KindName.METHOD;
            }
            case 137: {
                return KindName.CLASS;
            }
        }
        throw new AssertionError((Object)("Unexpected kind: " + n));
    }

    public static enum KindName implements Formattable
    {
        ANNOTATION("kindname.annotation"),
        CONSTRUCTOR("kindname.constructor"),
        INTERFACE("kindname.interface"),
        ENUM("kindname.enum"),
        STATIC("kindname.static"),
        TYPEVAR("kindname.type.variable"),
        BOUND("kindname.type.variable.bound"),
        VAR("kindname.variable"),
        VAL("kindname.value"),
        METHOD("kindname.method"),
        CLASS("kindname.class"),
        STATIC_INIT("kindname.static.init"),
        INSTANCE_INIT("kindname.instance.init"),
        PACKAGE("kindname.package");

        private final String name;

        private KindName(String string2) {
            this.name = string2;
        }

        public String toString() {
            return this.name;
        }

        @Override
        public String getKind() {
            return "Kindname";
        }

        @Override
        public String toString(Locale locale, Messages messages) {
            String string = this.toString();
            return messages.getLocalizedString(locale, "compiler.misc." + string, new Object[0]);
        }
    }
}

