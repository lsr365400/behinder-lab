/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.asm;

import sun.tools.java.MemberDefinition;

final class NameAndTypeData {
    MemberDefinition field;

    NameAndTypeData(MemberDefinition memberDefinition) {
        this.field = memberDefinition;
    }

    public int hashCode() {
        return this.field.getName().hashCode() * this.field.getType().hashCode();
    }

    public boolean equals(Object object) {
        if (object != null && object instanceof NameAndTypeData) {
            NameAndTypeData nameAndTypeData = (NameAndTypeData)object;
            return this.field.getName().equals(nameAndTypeData.field.getName()) && this.field.getType().equals(nameAndTypeData.field.getType());
        }
        return false;
    }

    public String toString() {
        return "%%" + this.field.toString() + "%%";
    }
}

