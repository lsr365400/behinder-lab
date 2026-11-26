/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

import sun.rmi.rmic.iiop.ClassType;
import sun.rmi.rmic.iiop.ContextStack;
import sun.rmi.rmic.iiop.IDLNames;
import sun.rmi.rmic.iiop.Type;
import sun.tools.java.ClassDefinition;
import sun.tools.java.CompilerError;
import sun.tools.java.Identifier;

public class SpecialClassType
extends ClassType {
    public static SpecialClassType forSpecial(ClassDefinition classDefinition, ContextStack contextStack) {
        if (contextStack.anyErrors()) {
            return null;
        }
        sun.tools.java.Type type = classDefinition.getType();
        String string = type.toString() + contextStack.getContextCodeString();
        Type type2 = SpecialClassType.getType(string, contextStack);
        if (type2 != null) {
            if (!(type2 instanceof SpecialClassType)) {
                return null;
            }
            return (SpecialClassType)type2;
        }
        int n = SpecialClassType.getTypeCode(type, classDefinition, contextStack);
        if (n != 0) {
            SpecialClassType specialClassType = new SpecialClassType(contextStack, n, classDefinition);
            SpecialClassType.putType(string, (Type)specialClassType, contextStack);
            contextStack.push(specialClassType);
            contextStack.pop(true);
            return specialClassType;
        }
        return null;
    }

    @Override
    public String getTypeDescription() {
        return "Special class";
    }

    private SpecialClassType(ContextStack contextStack, int n, ClassDefinition classDefinition) {
        super(contextStack, n | 0x10000000 | 0x4000000 | 0x2000000, classDefinition);
        Identifier identifier = classDefinition.getName();
        String string = null;
        String[] stringArray = null;
        boolean bl = contextStack.size() > 0 && contextStack.getContext().isConstant();
        switch (n) {
            case 512: {
                string = IDLNames.getTypeName(n, bl);
                if (bl) break;
                stringArray = IDL_CORBA_MODULE;
                break;
            }
            case 1024: {
                string = "_Object";
                stringArray = IDL_JAVA_LANG_MODULE;
            }
        }
        this.setNames(identifier, stringArray, string);
        if (!this.initParents(contextStack)) {
            throw new CompilerError("SpecialClassType found invalid parent.");
        }
        this.initialize(null, null, null, contextStack, false);
    }

    private static int getTypeCode(sun.tools.java.Type type, ClassDefinition classDefinition, ContextStack contextStack) {
        if (type.isType(10)) {
            Identifier identifier = type.getClassName();
            if (identifier == idJavaLangString) {
                return 512;
            }
            if (identifier == idJavaLangObject) {
                return 1024;
            }
        }
        return 0;
    }
}

