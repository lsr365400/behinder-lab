/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.jvm.ClassReader;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javadoc.DocEnv;
import java.util.EnumSet;
import javax.tools.JavaFileObject;

public class JavadocClassReader
extends ClassReader {
    private DocEnv docenv;
    private EnumSet<JavaFileObject.Kind> all = EnumSet.of(JavaFileObject.Kind.CLASS, JavaFileObject.Kind.SOURCE, JavaFileObject.Kind.HTML);
    private EnumSet<JavaFileObject.Kind> noSource = EnumSet.of(JavaFileObject.Kind.CLASS, JavaFileObject.Kind.HTML);

    public static JavadocClassReader instance0(Context context) {
        ClassReader classReader = (ClassReader)context.get(classReaderKey);
        if (classReader == null) {
            classReader = new JavadocClassReader(context);
        }
        return (JavadocClassReader)classReader;
    }

    public static void preRegister(Context context) {
        context.put(classReaderKey, new Context.Factory<ClassReader>(){

            @Override
            public ClassReader make(Context context) {
                return new JavadocClassReader(context);
            }
        });
    }

    public JavadocClassReader(Context context) {
        super(context, true);
        this.docenv = DocEnv.instance(context);
        this.preferSource = true;
    }

    @Override
    protected EnumSet<JavaFileObject.Kind> getPackageFileKinds() {
        return this.docenv.docClasses ? this.noSource : this.all;
    }

    @Override
    protected void extraFileActions(Symbol.PackageSymbol packageSymbol, JavaFileObject javaFileObject) {
        if (javaFileObject.isNameCompatible("package", JavaFileObject.Kind.HTML)) {
            this.docenv.getPackageDoc(packageSymbol).setDocPath(javaFileObject);
        }
    }
}

