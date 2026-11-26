/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import sun.tools.java.ClassFile;
import sun.tools.java.ClassPath;

public class ClassPathLoader
extends ClassLoader {
    private ClassPath classPath;

    public ClassPathLoader(ClassPath classPath) {
        this.classPath = classPath;
    }

    protected Class findClass(String string) throws ClassNotFoundException {
        byte[] byArray = this.loadClassData(string);
        return this.defineClass(string, byArray, 0, byArray.length);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private byte[] loadClassData(String string) throws ClassNotFoundException {
        String string2 = string.replace('.', File.separatorChar) + ".class";
        ClassFile classFile = this.classPath.getFile(string2);
        if (classFile != null) {
            IOException iOException = null;
            byte[] byArray = null;
            try {
                DataInputStream dataInputStream = new DataInputStream(classFile.getInputStream());
                byArray = new byte[(int)classFile.length()];
                try {
                    dataInputStream.readFully(byArray);
                } catch (IOException iOException2) {
                    byArray = null;
                    iOException = iOException2;
                } finally {
                    try {
                        dataInputStream.close();
                    } catch (IOException iOException3) {}
                }
            } catch (IOException iOException4) {
                iOException = iOException4;
            }
            if (byArray == null) {
                throw new ClassNotFoundException(string, iOException);
            }
            return byArray;
        }
        throw new ClassNotFoundException(string);
    }
}

