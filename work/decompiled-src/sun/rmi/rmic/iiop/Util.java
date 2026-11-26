/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

import com.sun.corba.se.impl.util.PackagePrefixChecker;
import java.io.File;
import sun.rmi.rmic.Constants;
import sun.rmi.rmic.iiop.BatchEnvironment;
import sun.tools.java.Identifier;

public final class Util
implements Constants {
    public static String packagePrefix() {
        return PackagePrefixChecker.packagePrefix();
    }

    private static File getOutputDirectoryFor(Identifier identifier, File file, BatchEnvironment batchEnvironment, boolean bl) {
        String string;
        File file2 = null;
        String string2 = string = identifier.getFlatName().toString().replace('.', '$');
        String string3 = null;
        String string4 = identifier.getQualifier().toString();
        if ((string4 = Util.correctPackageName(string4, bl, batchEnvironment.getStandardPackage())).length() > 0) {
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

    public static File getOutputDirectoryForIDL(Identifier identifier, File file, BatchEnvironment batchEnvironment) {
        return Util.getOutputDirectoryFor(identifier, file, batchEnvironment, true);
    }

    public static File getOutputDirectoryForStub(Identifier identifier, File file, BatchEnvironment batchEnvironment) {
        return Util.getOutputDirectoryFor(identifier, file, batchEnvironment, false);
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

    public static String correctPackageName(String string, boolean bl, boolean bl2) {
        if (bl) {
            return string;
        }
        if (bl2) {
            return string;
        }
        return PackagePrefixChecker.correctPackageName(string);
    }

    public static boolean isOffendingPackage(String string) {
        return PackagePrefixChecker.isOffendingPackage(string);
    }

    public static boolean hasOffendingPrefix(String string) {
        return PackagePrefixChecker.hasOffendingPrefix(string);
    }
}

