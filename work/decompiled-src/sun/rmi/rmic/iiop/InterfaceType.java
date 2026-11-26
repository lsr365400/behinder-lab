/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

import java.io.IOException;
import sun.rmi.rmic.IndentingWriter;
import sun.rmi.rmic.iiop.CompoundType;
import sun.rmi.rmic.iiop.ContextStack;
import sun.tools.java.ClassDefinition;
import sun.tools.java.CompilerError;

public abstract class InterfaceType
extends CompoundType {
    @Override
    public void print(IndentingWriter indentingWriter, boolean bl, boolean bl2, boolean bl3) throws IOException {
        if (this.isInner()) {
            indentingWriter.p("// " + this.getTypeDescription() + " (INNER)");
        } else {
            indentingWriter.p("// " + this.getTypeDescription() + "");
        }
        indentingWriter.pln(" (" + this.getRepositoryID() + ")\n");
        this.printPackageOpen(indentingWriter, bl2);
        if (!bl2) {
            indentingWriter.p("public ");
        }
        indentingWriter.p("interface " + this.getTypeName(false, bl2, false));
        this.printImplements(indentingWriter, "", bl, bl2, bl3);
        indentingWriter.plnI(" {");
        this.printMembers(indentingWriter, bl, bl2, bl3);
        indentingWriter.pln();
        this.printMethods(indentingWriter, bl, bl2, bl3);
        indentingWriter.pln();
        if (bl2) {
            indentingWriter.pOln("};");
        } else {
            indentingWriter.pOln("}");
        }
        this.printPackageClose(indentingWriter, bl2);
    }

    protected InterfaceType(ContextStack contextStack, int n, ClassDefinition classDefinition) {
        super(contextStack, n, classDefinition);
        if ((n & 0x8000000) == 0 || !classDefinition.isInterface()) {
            throw new CompilerError("Not an interface");
        }
    }

    protected InterfaceType(ContextStack contextStack, ClassDefinition classDefinition, int n) {
        super(contextStack, classDefinition, n);
        if ((n & 0x8000000) == 0 || !classDefinition.isInterface()) {
            throw new CompilerError("Not an interface");
        }
    }
}

