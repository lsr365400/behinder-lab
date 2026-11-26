/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.AttributeException;
import com.sun.tools.classfile.Attributes;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPoolException;
import com.sun.tools.classfile.Instruction;
import java.io.IOException;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class Code_attribute
extends Attribute {
    public final int max_stack;
    public final int max_locals;
    public final int code_length;
    public final byte[] code;
    public final int exception_table_length;
    public final Exception_data[] exception_table;
    public final Attributes attributes;

    Code_attribute(ClassReader classReader, int n, int n2) throws IOException, ConstantPoolException {
        super(n, n2);
        this.max_stack = classReader.readUnsignedShort();
        this.max_locals = classReader.readUnsignedShort();
        this.code_length = classReader.readInt();
        this.code = new byte[this.code_length];
        classReader.readFully(this.code);
        this.exception_table_length = classReader.readUnsignedShort();
        this.exception_table = new Exception_data[this.exception_table_length];
        for (int i = 0; i < this.exception_table_length; ++i) {
            this.exception_table[i] = new Exception_data(classReader);
        }
        this.attributes = new Attributes(classReader);
    }

    public int getByte(int n) throws InvalidIndex {
        if (n < 0 || n >= this.code.length) {
            throw new InvalidIndex(n);
        }
        return this.code[n];
    }

    public int getUnsignedByte(int n) throws InvalidIndex {
        if (n < 0 || n >= this.code.length) {
            throw new InvalidIndex(n);
        }
        return this.code[n] & 0xFF;
    }

    public int getShort(int n) throws InvalidIndex {
        if (n < 0 || n + 1 >= this.code.length) {
            throw new InvalidIndex(n);
        }
        return this.code[n] << 8 | this.code[n + 1] & 0xFF;
    }

    public int getUnsignedShort(int n) throws InvalidIndex {
        if (n < 0 || n + 1 >= this.code.length) {
            throw new InvalidIndex(n);
        }
        return (this.code[n] << 8 | this.code[n + 1] & 0xFF) & 0xFFFF;
    }

    public int getInt(int n) throws InvalidIndex {
        if (n < 0 || n + 3 >= this.code.length) {
            throw new InvalidIndex(n);
        }
        return this.getShort(n) << 16 | this.getShort(n + 2) & 0xFFFF;
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitCode(this, d);
    }

    public Iterable<Instruction> getInstructions() {
        return new Iterable<Instruction>(){

            @Override
            public Iterator<Instruction> iterator() {
                return new Iterator<Instruction>(){
                    Instruction current = null;
                    int pc = 0;
                    Instruction next;
                    {
                        this.next = new Instruction(Code_attribute.this.code, this.pc);
                    }

                    @Override
                    public boolean hasNext() {
                        return this.next != null;
                    }

                    @Override
                    public Instruction next() {
                        if (this.next == null) {
                            throw new NoSuchElementException();
                        }
                        this.current = this.next;
                        this.pc += this.current.length();
                        this.next = this.pc < Code_attribute.this.code.length ? new Instruction(Code_attribute.this.code, this.pc) : null;
                        return this.current;
                    }

                    @Override
                    public void remove() {
                        throw new UnsupportedOperationException("Not supported.");
                    }
                };
            }
        };
    }

    public static class Exception_data {
        public final int start_pc;
        public final int end_pc;
        public final int handler_pc;
        public final int catch_type;

        Exception_data(ClassReader classReader) throws IOException {
            this.start_pc = classReader.readUnsignedShort();
            this.end_pc = classReader.readUnsignedShort();
            this.handler_pc = classReader.readUnsignedShort();
            this.catch_type = classReader.readUnsignedShort();
        }
    }

    public static class InvalidIndex
    extends AttributeException {
        private static final long serialVersionUID = -8904527774589382802L;
        public final int index;

        InvalidIndex(int n) {
            this.index = n;
        }

        @Override
        public String getMessage() {
            return "invalid index " + this.index + " in Code attribute";
        }
    }
}

