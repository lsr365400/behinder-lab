/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.AttributeException;
import com.sun.tools.classfile.ClassReader;
import java.io.IOException;

public class BootstrapMethods_attribute
extends Attribute {
    public final BootstrapMethodSpecifier[] bootstrap_method_specifiers;

    BootstrapMethods_attribute(ClassReader classReader, int n, int n2) throws IOException, AttributeException {
        super(n, n2);
        int n3 = classReader.readUnsignedShort();
        this.bootstrap_method_specifiers = new BootstrapMethodSpecifier[n3];
        for (int i = 0; i < this.bootstrap_method_specifiers.length; ++i) {
            this.bootstrap_method_specifiers[i] = new BootstrapMethodSpecifier(classReader);
        }
    }

    public BootstrapMethods_attribute(int n, BootstrapMethodSpecifier[] bootstrapMethodSpecifierArray) {
        super(n, BootstrapMethods_attribute.length(bootstrapMethodSpecifierArray));
        this.bootstrap_method_specifiers = bootstrapMethodSpecifierArray;
    }

    public static int length(BootstrapMethodSpecifier[] bootstrapMethodSpecifierArray) {
        int n = 2;
        for (BootstrapMethodSpecifier bootstrapMethodSpecifier : bootstrapMethodSpecifierArray) {
            n += bootstrapMethodSpecifier.length();
        }
        return n;
    }

    public <R, P> R accept(Attribute.Visitor<R, P> visitor, P p) {
        return visitor.visitBootstrapMethods(this, p);
    }

    public static class BootstrapMethodSpecifier {
        public int bootstrap_method_ref;
        public int[] bootstrap_arguments;

        public BootstrapMethodSpecifier(int n, int[] nArray) {
            this.bootstrap_method_ref = n;
            this.bootstrap_arguments = nArray;
        }

        BootstrapMethodSpecifier(ClassReader classReader) throws IOException {
            this.bootstrap_method_ref = classReader.readUnsignedShort();
            int n = classReader.readUnsignedShort();
            this.bootstrap_arguments = new int[n];
            for (int i = 0; i < this.bootstrap_arguments.length; ++i) {
                this.bootstrap_arguments[i] = classReader.readUnsignedShort();
            }
        }

        int length() {
            return 4 + this.bootstrap_arguments.length * 2;
        }
    }
}

