/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import java.io.File;
import java.util.Hashtable;
import java.util.zip.ZipFile;

class ClassPathEntry {
    File dir;
    ZipFile zip;
    Hashtable subdirs = new Hashtable(29);

    ClassPathEntry() {
    }

    String[] getFiles(String string) {
        String[] stringArray = (String[])this.subdirs.get(string);
        if (stringArray == null) {
            File file = new File(this.dir.getPath(), string);
            if (file.isDirectory()) {
                stringArray = file.list();
                if (stringArray == null) {
                    stringArray = new String[]{};
                }
                if (stringArray.length == 0) {
                    String[] stringArray2 = new String[]{""};
                    stringArray = stringArray2;
                }
            } else {
                stringArray = new String[]{};
            }
            this.subdirs.put(string, stringArray);
        }
        return stringArray;
    }
}

