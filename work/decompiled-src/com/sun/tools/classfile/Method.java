/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.AccessFlags;
import com.sun.tools.classfile.Attributes;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import com.sun.tools.classfile.Descriptor;
import java.io.IOException;

public class Method {
    public final AccessFlags access_flags;
    public final int name_index;
    public final Descriptor descriptor;
    public final Attributes attributes;

    Method(ClassReader classReader) throws IOException {
        this.access_flags = new AccessFlags(classReader);
        this.name_index = classReader.readUnsignedShort();
        this.descriptor = new Descriptor(classReader);
        this.attributes = new Attributes(classReader);
    }

    public Method(AccessFlags accessFlags, int n, Descriptor descriptor, Attributes attributes) {
        this.access_flags = accessFlags;
        this.name_index = n;
        this.descriptor = descriptor;
        this.attributes = attributes;
    }

    public int byteLength() {
        return 6 + this.attributes.byteLength();
    }

    public String getName(ConstantPool constantPool) throws ConstantPoolException {
        return constantPool.getUTF8Value(this.name_index);
    }
}

