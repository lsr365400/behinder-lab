/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassFile;
import com.sun.tools.classfile.ConstantPool;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

public class ClassReader {
    private DataInputStream in;
    private ClassFile classFile;
    private Attribute.Factory attributeFactory;

    ClassReader(ClassFile classFile, InputStream inputStream2, Attribute.Factory factory2) throws IOException {
        classFile.getClass();
        factory2.getClass();
        this.classFile = classFile;
        this.in = new DataInputStream(new BufferedInputStream(inputStream2));
        this.attributeFactory = factory2;
    }

    ClassFile getClassFile() {
        return this.classFile;
    }

    ConstantPool getConstantPool() {
        return this.classFile.constant_pool;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public Attribute readAttribute() throws IOException {
        int n = this.readUnsignedShort();
        int n2 = this.readInt();
        byte[] byArray = new byte[n2];
        this.readFully(byArray);
        DataInputStream dataInputStream = this.in;
        this.in = new DataInputStream(new ByteArrayInputStream(byArray));
        try {
            Attribute attribute = this.attributeFactory.createAttribute(this, n, byArray);
            return attribute;
        } finally {
            this.in = dataInputStream;
        }
    }

    public void readFully(byte[] byArray) throws IOException {
        this.in.readFully(byArray);
    }

    public int readUnsignedByte() throws IOException {
        return this.in.readUnsignedByte();
    }

    public int readUnsignedShort() throws IOException {
        return this.in.readUnsignedShort();
    }

    public int readInt() throws IOException {
        return this.in.readInt();
    }

    public long readLong() throws IOException {
        return this.in.readLong();
    }

    public float readFloat() throws IOException {
        return this.in.readFloat();
    }

    public double readDouble() throws IOException {
        return this.in.readDouble();
    }

    public String readUTF() throws IOException {
        return this.in.readUTF();
    }
}

