/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

import java.util.Vector;
import sun.rmi.rmic.iiop.ContextStack;
import sun.rmi.rmic.iiop.InterfaceType;
import sun.rmi.rmic.iiop.Type;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.CompilerError;

public class NCInterfaceType
extends InterfaceType {
    public static NCInterfaceType forNCInterface(ClassDefinition classDefinition, ContextStack contextStack) {
        if (contextStack.anyErrors()) {
            return null;
        }
        boolean bl = false;
        try {
            sun.tools.java.Type type = classDefinition.getType();
            Type type2 = NCInterfaceType.getType(type, contextStack);
            if (type2 != null) {
                if (!(type2 instanceof NCInterfaceType)) {
                    return null;
                }
                return (NCInterfaceType)type2;
            }
            NCInterfaceType nCInterfaceType = new NCInterfaceType(contextStack, classDefinition);
            NCInterfaceType.putType(type, (Type)nCInterfaceType, contextStack);
            contextStack.push(nCInterfaceType);
            bl = true;
            if (nCInterfaceType.initialize(contextStack)) {
                contextStack.pop(true);
                return nCInterfaceType;
            }
            NCInterfaceType.removeType(type, contextStack);
            contextStack.pop(false);
            return null;
        } catch (CompilerError compilerError) {
            if (bl) {
                contextStack.pop(false);
            }
            return null;
        }
    }

    @Override
    public String getTypeDescription() {
        return "Non-conforming interface";
    }

    private NCInterfaceType(ContextStack contextStack, ClassDefinition classDefinition) {
        super(contextStack, classDefinition, 0xA004000);
    }

    private boolean initialize(ContextStack contextStack) {
        if (contextStack.getEnv().getParseNonConforming()) {
            Vector vector = new Vector();
            Vector vector2 = new Vector();
            Vector vector3 = new Vector();
            try {
                this.addNonRemoteInterfaces(vector, contextStack);
                return this.addAllMethods(this.getClassDefinition(), vector2, false, false, contextStack) == null || !this.addConformingConstants(vector3, false, contextStack) || this.initialize(vector, vector2, vector3, contextStack, false);
            } catch (ClassNotFound classNotFound) {
                NCInterfaceType.classNotFound(contextStack, classNotFound);
                return false;
            }
        }
        return this.initialize(null, null, null, contextStack, false);
    }
}

