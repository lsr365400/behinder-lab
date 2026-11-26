/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import java.io.File;
import java.io.IOException;
import java.util.Enumeration;
import sun.tools.java.ClassFile;
import sun.tools.java.ClassPath;
import sun.tools.java.Identifier;
import sun.tools.java.Type;

public class Package {
    ClassPath sourcePath;
    ClassPath binaryPath;
    String pkg;

    public Package(ClassPath classPath, Identifier identifier) throws IOException {
        this(classPath, classPath, identifier);
    }

    public Package(ClassPath classPath, ClassPath classPath2, Identifier identifier) throws IOException {
        if (identifier.isInner()) {
            identifier = Identifier.lookup(identifier.getQualifier(), identifier.getFlatName());
        }
        this.sourcePath = classPath;
        this.binaryPath = classPath2;
        this.pkg = identifier.toString().replace('.', File.separatorChar);
    }

    public boolean classExists(Identifier identifier) {
        return this.getBinaryFile(identifier) != null || !identifier.isInner() && this.getSourceFile(identifier) != null;
    }

    public boolean exists() {
        ClassFile classFile = this.binaryPath.getDirectory(this.pkg);
        if (classFile != null && classFile.isDirectory()) {
            return true;
        }
        if (this.sourcePath != this.binaryPath && (classFile = this.sourcePath.getDirectory(this.pkg)) != null && classFile.isDirectory()) {
            return true;
        }
        String string = this.pkg + File.separator;
        return this.binaryPath.getFiles(string, ".class").hasMoreElements() || this.sourcePath.getFiles(string, ".java").hasMoreElements();
    }

    private String makeName(String string) {
        return this.pkg.equals("") ? string : this.pkg + File.separator + string;
    }

    public ClassFile getBinaryFile(Identifier identifier) {
        identifier = Type.mangleInnerType(identifier);
        String string = identifier.toString() + ".class";
        return this.binaryPath.getFile(this.makeName(string));
    }

    public ClassFile getSourceFile(Identifier identifier) {
        identifier = identifier.getTopName();
        String string = identifier.toString() + ".java";
        return this.sourcePath.getFile(this.makeName(string));
    }

    public ClassFile getSourceFile(String string) {
        if (string.endsWith(".java")) {
            return this.sourcePath.getFile(this.makeName(string));
        }
        return null;
    }

    public Enumeration getSourceFiles() {
        return this.sourcePath.getFiles(this.pkg, ".java");
    }

    public Enumeration getBinaryFiles() {
        return this.binaryPath.getFiles(this.pkg, ".class");
    }

    public String toString() {
        if (this.pkg.equals("")) {
            return "unnamed package";
        }
        return "package " + this.pkg;
    }
}

