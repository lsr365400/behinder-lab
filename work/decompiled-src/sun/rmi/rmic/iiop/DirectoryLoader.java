/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

import java.io.File;
import java.io.FileInputStream;
import java.util.Hashtable;

public class DirectoryLoader
extends ClassLoader {
    private Hashtable cache;
    private File root;

    public DirectoryLoader(File file) {
        this.cache = new Hashtable();
        if (file == null || !file.isDirectory()) {
            throw new IllegalArgumentException();
        }
        this.root = file;
    }

    private DirectoryLoader() {
    }

    public Class loadClass(String string) throws ClassNotFoundException {
        return this.loadClass(string, true);
    }

    public synchronized Class loadClass(String string, boolean bl) throws ClassNotFoundException {
        Class<?> clazz = (Class<?>)this.cache.get(string);
        if (clazz == null) {
            try {
                clazz = super.findSystemClass(string);
            } catch (ClassNotFoundException classNotFoundException) {
                byte[] byArray = this.getClassFileData(string);
                if (byArray == null) {
                    throw new ClassNotFoundException();
                }
                clazz = this.defineClass(byArray, 0, byArray.length);
                if (clazz == null) {
                    throw new ClassFormatError();
                }
                if (bl) {
                    this.resolveClass(clazz);
                }
                this.cache.put(string, clazz);
            }
        }
        return clazz;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private byte[] getClassFileData(String string) {
        byte[] byArray = null;
        FileInputStream fileInputStream = null;
        File file = new File(this.root, string.replace('.', File.separatorChar) + ".class");
        try {
            fileInputStream = new FileInputStream(file);
            byArray = new byte[fileInputStream.available()];
            fileInputStream.read(byArray);
        } catch (ThreadDeath threadDeath) {
            throw threadDeath;
        } catch (Throwable throwable) {
        } finally {
            if (fileInputStream != null) {
                try {
                    fileInputStream.close();
                } catch (ThreadDeath threadDeath) {
                    throw threadDeath;
                } catch (Throwable throwable) {}
            }
        }
        return byArray;
    }
}

