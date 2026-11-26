/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.nio;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.Path;
import javax.tools.FileObject;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;

public interface PathFileManager
extends JavaFileManager {
    public FileSystem getDefaultFileSystem();

    public void setDefaultFileSystem(FileSystem var1);

    public Iterable<? extends JavaFileObject> getJavaFileObjectsFromPaths(Iterable<? extends Path> var1);

    public Iterable<? extends JavaFileObject> getJavaFileObjects(Path ... var1);

    public Path getPath(FileObject var1);

    public Iterable<? extends Path> getLocation(JavaFileManager.Location var1);

    public void setLocation(JavaFileManager.Location var1, Iterable<? extends Path> var2) throws IOException;
}

