/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.javac;

import sun.tools.asm.Assembler;
import sun.tools.java.MemberDefinition;

@Deprecated
final class CompilerMember
implements Comparable {
    MemberDefinition field;
    Assembler asm;
    Object value;
    String name;
    String sig;
    String key;

    CompilerMember(MemberDefinition memberDefinition, Assembler assembler) {
        this.field = memberDefinition;
        this.asm = assembler;
        this.name = memberDefinition.getName().toString();
        this.sig = memberDefinition.getType().getTypeSignature();
    }

    public int compareTo(Object object) {
        CompilerMember compilerMember = (CompilerMember)object;
        return this.getKey().compareTo(compilerMember.getKey());
    }

    String getKey() {
        if (this.key == null) {
            this.key = this.name + this.sig;
        }
        return this.key;
    }
}

