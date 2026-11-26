/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic;

import java.io.File;
import sun.rmi.rmic.BatchEnvironment;
import sun.rmi.rmic.Constants;
import sun.tools.java.Identifier;

public class Util
implements Constants {
    public static File getOutputDirectoryFor(Identifier identifier, File file, BatchEnvironment batchEnvironment) {
        String string;
        File file2 = null;
        String string2 = string = identifier.getFlatName().toString().replace('.', '$');
        String string3 = null;
        String string4 = identifier.getQualifier().toString();
        if (string4.length() > 0) {
            string2 = string4 + "." + string;
            string3 = string4.replace('.', File.separatorChar);
        }
        if (file != null) {
            if (string3 != null) {
                file2 = new File(file, string3);
                Util.ensureDirectory(file2, batchEnvironment);
            } else {
                file2 = file;
            }
        } else {
            String string5 = System.getProperty("user.dir");
            File file3 = new File(string5);
            if (string3 == null) {
                file2 = file3;
            } else {
                file2 = new File(file3, string3);
                Util.ensureDirectory(file2, batchEnvironment);
            }
        }
        return file2;
    }

    private static void ensureDirectory(File file, BatchEnvironment batchEnvironment) {
        if (!file.exists()) {
            file.mkdirs();
            if (!file.exists()) {
                batchEnvironment.error(0L, "rmic.cannot.create.dir", file.getAbsolutePath());
                throw new InternalError();
            }
        }
    }
}

