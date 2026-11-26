/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import sun.tools.java.MemberDefinition;

public class AmbiguousMember
extends Exception {
    public MemberDefinition field1;
    public MemberDefinition field2;

    public AmbiguousMember(MemberDefinition memberDefinition, MemberDefinition memberDefinition2) {
        super(memberDefinition.getName() + " + " + memberDefinition2.getName());
        this.field1 = memberDefinition;
        this.field2 = memberDefinition2;
    }
}

