/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

import java.util.Vector;
import sun.rmi.rmic.iiop.ClassType;
import sun.rmi.rmic.iiop.ContextStack;
import sun.rmi.rmic.iiop.Type;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.CompilerError;

public class NCClassType
extends ClassType {
    public static NCClassType forNCClass(ClassDefinition classDefinition, ContextStack contextStack) {
        if (contextStack.anyErrors()) {
            return null;
        }
        boolean bl = false;
        try {
            sun.tools.java.Type type = classDefinition.getType();
            Type type2 = NCClassType.getType(type, contextStack);
            if (type2 != null) {
                if (!(type2 instanceof NCClassType)) {
                    return null;
                }
                return (NCClassType)type2;
            }
            NCClassType nCClassType = new NCClassType(contextStack, classDefinition);
            NCClassType.putType(type, (Type)nCClassType, contextStack);
            contextStack.push(nCClassType);
            bl = true;
            if (nCClassType.initialize(contextStack)) {
                contextStack.pop(true);
                return nCClassType;
            }
            NCClassType.removeType(type, contextStack);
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
        return this.addExceptionDescription("Non-conforming class");
    }

    private NCClassType(ContextStack contextStack, ClassDefinition classDefinition) {
        super(contextStack, classDefinition, 0x6020000);
    }

    private boolean initialize(ContextStack contextStack) {
        if (!this.initParents(contextStack)) {
            return false;
        }
        if (contextStack.getEnv().getParseNonConforming()) {
            Vector vector = new Vector();
            Vector vector2 = new Vector();
            Vector vector3 = new Vector();
            try {
                return this.addAllMethods(this.getClassDefinition(), vector2, false, false, contextStack) == null || this.updateParentClassMethods(this.getClassDefinition(), vector2, false, contextStack) == null || !this.addConformingConstants(vector3, false, contextStack) || this.initialize(vector, vector2, vector3, contextStack, false);
            } catch (ClassNotFound classNotFound) {
                NCClassType.classNotFound(contextStack, classNotFound);
                return false;
            }
        }
        return this.initialize(null, null, null, contextStack, false);
    }
}

