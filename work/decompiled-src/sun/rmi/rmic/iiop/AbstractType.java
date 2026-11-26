/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

import java.util.Vector;
import sun.rmi.rmic.iiop.BatchEnvironment;
import sun.rmi.rmic.iiop.CompoundType;
import sun.rmi.rmic.iiop.ContextStack;
import sun.rmi.rmic.iiop.RemoteType;
import sun.rmi.rmic.iiop.Type;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.CompilerError;

public class AbstractType
extends RemoteType {
    public static AbstractType forAbstract(ClassDefinition classDefinition, ContextStack contextStack, boolean bl) {
        AbstractType abstractType;
        block7: {
            boolean bl2 = false;
            abstractType = null;
            try {
                sun.tools.java.Type type = classDefinition.getType();
                Type type2 = AbstractType.getType(type, contextStack);
                if (type2 != null) {
                    if (!(type2 instanceof AbstractType)) {
                        return null;
                    }
                    return (AbstractType)type2;
                }
                if (AbstractType.couldBeAbstract(contextStack, classDefinition, bl)) {
                    AbstractType abstractType2 = new AbstractType(contextStack, classDefinition);
                    AbstractType.putType(type, (Type)abstractType2, contextStack);
                    contextStack.push(abstractType2);
                    bl2 = true;
                    if (abstractType2.initialize(bl, contextStack)) {
                        contextStack.pop(true);
                        abstractType = abstractType2;
                    } else {
                        AbstractType.removeType(type, contextStack);
                        contextStack.pop(false);
                    }
                }
            } catch (CompilerError compilerError) {
                if (!bl2) break block7;
                contextStack.pop(false);
            }
        }
        return abstractType;
    }

    @Override
    public String getTypeDescription() {
        return "Abstract interface";
    }

    private AbstractType(ContextStack contextStack, ClassDefinition classDefinition) {
        super(contextStack, classDefinition, 0xA002000);
    }

    private static boolean couldBeAbstract(ContextStack contextStack, ClassDefinition classDefinition, boolean bl) {
        boolean bl2 = false;
        if (classDefinition.isInterface()) {
            BatchEnvironment batchEnvironment = contextStack.getEnv();
            try {
                boolean bl3 = bl2 = !batchEnvironment.defRemote.implementedBy(batchEnvironment, classDefinition.getClassDeclaration());
                if (!bl2) {
                    AbstractType.failedConstraint(15, bl, contextStack, classDefinition.getName());
                }
            } catch (ClassNotFound classNotFound) {
                AbstractType.classNotFound(contextStack, classNotFound);
            }
        } else {
            AbstractType.failedConstraint(14, bl, contextStack, classDefinition.getName());
        }
        return bl2;
    }

    private boolean initialize(boolean bl, ContextStack contextStack) {
        boolean bl2 = false;
        ClassDefinition classDefinition = this.getClassDefinition();
        try {
            Vector vector = new Vector();
            if (this.addAllMethods(classDefinition, vector, true, bl, contextStack) != null) {
                boolean bl3 = true;
                if (vector.size() > 0) {
                    for (int i = 0; i < vector.size(); ++i) {
                        if (this.isConformingRemoteMethod((CompoundType.Method)vector.elementAt(i), true)) continue;
                        bl3 = false;
                    }
                }
                if (bl3) {
                    bl2 = this.initialize(null, vector, null, contextStack, bl);
                }
            }
        } catch (ClassNotFound classNotFound) {
            AbstractType.classNotFound(contextStack, classNotFound);
        }
        return bl2;
    }
}

