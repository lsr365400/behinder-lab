/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.api;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import javax.tools.FileObject;
import javax.tools.ForwardingJavaFileManager;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;

public class WrappingJavaFileManager<M extends JavaFileManager>
extends ForwardingJavaFileManager<M> {
    protected WrappingJavaFileManager(M m) {
        super(m);
    }

    protected FileObject wrap(FileObject fileObject) {
        return fileObject;
    }

    protected JavaFileObject wrap(JavaFileObject javaFileObject) {
        return (JavaFileObject)this.wrap((FileObject)javaFileObject);
    }

    protected FileObject unwrap(FileObject fileObject) {
        return fileObject;
    }

    protected JavaFileObject unwrap(JavaFileObject javaFileObject) {
        return (JavaFileObject)this.unwrap((FileObject)javaFileObject);
    }

    protected Iterable<JavaFileObject> wrap(Iterable<JavaFileObject> iterable) {
        ArrayList<JavaFileObject> arrayList = new ArrayList<JavaFileObject>();
        for (JavaFileObject javaFileObject : iterable) {
            arrayList.add(this.wrap(javaFileObject));
        }
        return Collections.unmodifiableList(arrayList);
    }

    protected URI unwrap(URI uRI) {
        return uRI;
    }

    @Override
    public Iterable<JavaFileObject> list(JavaFileManager.Location location, String string, Set<JavaFileObject.Kind> set, boolean bl) throws IOException {
        return this.wrap(super.list(location, string, set, bl));
    }

    @Override
    public String inferBinaryName(JavaFileManager.Location location, JavaFileObject javaFileObject) {
        return super.inferBinaryName(location, this.unwrap(javaFileObject));
    }

    @Override
    public JavaFileObject getJavaFileForInput(JavaFileManager.Location location, String string, JavaFileObject.Kind kind) throws IOException {
        return this.wrap(super.getJavaFileForInput(location, string, kind));
    }

    @Override
    public JavaFileObject getJavaFileForOutput(JavaFileManager.Location location, String string, JavaFileObject.Kind kind, FileObject fileObject) throws IOException {
        return this.wrap(super.getJavaFileForOutput(location, string, kind, this.unwrap(fileObject)));
    }

    @Override
    public FileObject getFileForInput(JavaFileManager.Location location, String string, String string2) throws IOException {
        return this.wrap(super.getFileForInput(location, string, string2));
    }

    @Override
    public FileObject getFileForOutput(JavaFileManager.Location location, String string, String string2, FileObject fileObject) throws IOException {
        return this.wrap(super.getFileForOutput(location, string, string2, this.unwrap(fileObject)));
    }
}

