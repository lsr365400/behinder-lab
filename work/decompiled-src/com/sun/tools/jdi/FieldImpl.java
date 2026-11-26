/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.Field;
import com.sun.jdi.Type;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.JNITypeParser;
import com.sun.tools.jdi.ReferenceTypeImpl;
import com.sun.tools.jdi.TypeComponentImpl;
import com.sun.tools.jdi.ValueContainer;

public class FieldImpl
extends TypeComponentImpl
implements Field,
ValueContainer {
    FieldImpl(VirtualMachine virtualMachine, ReferenceTypeImpl referenceTypeImpl, long l, String string, String string2, String string3, int n) {
        super(virtualMachine, referenceTypeImpl, l, string, string2, string3, n);
    }

    @Override
    public boolean equals(Object object) {
        if (object != null && object instanceof FieldImpl) {
            FieldImpl fieldImpl = (FieldImpl)object;
            return this.declaringType().equals(fieldImpl.declaringType()) && this.ref() == fieldImpl.ref() && super.equals(object);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return (int)this.ref();
    }

    @Override
    public int compareTo(Field field) {
        ReferenceTypeImpl referenceTypeImpl = (ReferenceTypeImpl)this.declaringType();
        int n = referenceTypeImpl.compareTo(field.declaringType());
        if (n == 0) {
            n = referenceTypeImpl.indexOf(this) - referenceTypeImpl.indexOf(field);
        }
        return n;
    }

    @Override
    public Type type() throws ClassNotLoadedException {
        return this.findType(this.signature());
    }

    @Override
    public Type findType(String string) throws ClassNotLoadedException {
        ReferenceTypeImpl referenceTypeImpl = (ReferenceTypeImpl)this.declaringType();
        return referenceTypeImpl.findType(string);
    }

    @Override
    public String typeName() {
        JNITypeParser jNITypeParser = new JNITypeParser(this.signature());
        return jNITypeParser.typeName();
    }

    @Override
    public boolean isTransient() {
        return this.isModifierSet(128);
    }

    @Override
    public boolean isVolatile() {
        return this.isModifierSet(64);
    }

    @Override
    public boolean isEnumConstant() {
        return this.isModifierSet(16384);
    }

    @Override
    public String toString() {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(this.declaringType().name());
        stringBuffer.append('.');
        stringBuffer.append(this.name());
        return stringBuffer.toString();
    }
}

