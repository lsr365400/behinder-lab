/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;
import java.nio.charset.Charset;

public class SourceDebugExtension_attribute
extends Attribute {
    private static final Charset UTF8 = Charset.forName("UTF-8");
    public final byte[] debug_extension;

    SourceDebugExtension_attribute(ClassReader classReader, int n, int n2) throws IOException {
        super(n, n2);
        this.debug_extension = new byte[this.attribute_length];
        classReader.readFully(this.debug_extension);
    }

    public SourceDebugExtension_attribute(ConstantPool constantPool, byte[] byArray) throws ConstantPoolException {
        this(constantPool.getUTF8Index("SourceDebugExtension"), byArray);
    }

    public SourceDebugExtension_attribute(int n, byte[] byArray) {
        super(n, byArray.length);
        this.debug_extension = byArray;
    }

    public String getValue() {
        return new String(this.debug_extension, UTF8);
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitSourceDebugExtension(this, d);
    }
}

