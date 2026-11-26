/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.som.cff;

import com.sun.tools.corba.se.idl.som.cff.NamedDataInputStream;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

public abstract class FileLocator {
    static final Properties pp = System.getProperties();
    static final String classPath = pp.getProperty("java.class.path", ".");
    static final String pathSeparator = pp.getProperty("path.separator", ";");

    public static DataInputStream locateClassFile(String string) throws FileNotFoundException, IOException {
        NamedDataInputStream namedDataInputStream;
        String string2;
        boolean bl = true;
        String string3 = "";
        File file = null;
        StringTokenizer stringTokenizer = new StringTokenizer(classPath, pathSeparator, false);
        String string4 = string.replace('.', File.separatorChar) + ".class";
        while (stringTokenizer.hasMoreTokens() && bl) {
            try {
                string3 = stringTokenizer.nextToken();
            } catch (NoSuchElementException noSuchElementException) {
                break;
            }
            int n = string3.length();
            String string5 = string2 = n > 3 ? string3.substring(n - 4) : "";
            if (string2.equalsIgnoreCase(".zip") || string2.equalsIgnoreCase(".jar")) {
                try {
                    namedDataInputStream = FileLocator.locateInZipFile(string3, string, true, true);
                    if (namedDataInputStream == null) continue;
                    return namedDataInputStream;
                } catch (ZipException zipException) {
                    continue;
                } catch (IOException iOException) {
                    continue;
                }
            }
            try {
                file = new File(string3 + File.separator + string4);
            } catch (NullPointerException nullPointerException) {
                continue;
            }
            if (file == null || !file.exists()) continue;
            bl = false;
        }
        if (bl) {
            int n = string.lastIndexOf(46);
            string2 = n >= 0 ? string.substring(n + 1) : string;
            namedDataInputStream = new NamedDataInputStream(new BufferedInputStream(new FileInputStream(string2 + ".class")), string2 + ".class", false);
            return namedDataInputStream;
        }
        namedDataInputStream = new NamedDataInputStream(new BufferedInputStream(new FileInputStream(file)), string3 + File.separator + string4, false);
        return namedDataInputStream;
    }

    public static DataInputStream locateLocaleSpecificFileInClassPath(String string) throws FileNotFoundException, IOException {
        String string2;
        String string3;
        String string4 = "_" + Locale.getDefault().toString();
        int n = string.lastIndexOf(47);
        int n2 = string.lastIndexOf(46);
        DataInputStream dataInputStream = null;
        boolean bl = false;
        if (n2 > 0 && n2 > n) {
            string3 = string.substring(0, n2);
            string2 = string.substring(n2);
        } else {
            string3 = string;
            string2 = "";
        }
        while (true) {
            if (bl) {
                dataInputStream = FileLocator.locateFileInClassPath(string);
            } else {
                try {
                    dataInputStream = FileLocator.locateFileInClassPath(string3 + string4 + string2);
                } catch (Exception exception) {
                    // empty catch block
                }
            }
            if (dataInputStream != null || bl) break;
            int n3 = string4.lastIndexOf(95);
            if (n3 > 0) {
                string4 = string4.substring(0, n3);
                continue;
            }
            bl = true;
        }
        return dataInputStream;
    }

    public static DataInputStream locateFileInClassPath(String string) throws FileNotFoundException, IOException {
        NamedDataInputStream namedDataInputStream;
        String string2;
        boolean bl = true;
        String string3 = "";
        File file = null;
        String string4 = File.separatorChar == '/' ? string : string.replace(File.separatorChar, '/');
        String string5 = File.separatorChar == '/' ? string : string.replace('/', File.separatorChar);
        StringTokenizer stringTokenizer = new StringTokenizer(classPath, pathSeparator, false);
        while (stringTokenizer.hasMoreTokens() && bl) {
            try {
                string3 = stringTokenizer.nextToken();
            } catch (NoSuchElementException noSuchElementException) {
                break;
            }
            int n = string3.length();
            String string6 = string2 = n > 3 ? string3.substring(n - 4) : "";
            if (string2.equalsIgnoreCase(".zip") || string2.equalsIgnoreCase(".jar")) {
                try {
                    namedDataInputStream = FileLocator.locateInZipFile(string3, string4, false, false);
                    if (namedDataInputStream == null) continue;
                    return namedDataInputStream;
                } catch (ZipException zipException) {
                    continue;
                } catch (IOException iOException) {
                    continue;
                }
            }
            try {
                file = new File(string3 + File.separator + string5);
            } catch (NullPointerException nullPointerException) {
                continue;
            }
            if (file == null || !file.exists()) continue;
            bl = false;
        }
        if (bl) {
            int n = string5.lastIndexOf(File.separator);
            string2 = n >= 0 ? string5.substring(n + 1) : string5;
            namedDataInputStream = new NamedDataInputStream(new BufferedInputStream(new FileInputStream(string2)), string2, false);
            return namedDataInputStream;
        }
        namedDataInputStream = new NamedDataInputStream(new BufferedInputStream(new FileInputStream(file)), string3 + File.separator + string5, false);
        return namedDataInputStream;
    }

    public static String getFileNameFromStream(DataInputStream dataInputStream) {
        if (dataInputStream instanceof NamedDataInputStream) {
            return ((NamedDataInputStream)dataInputStream).fullyQualifiedFileName;
        }
        return "";
    }

    public static boolean isZipFileAssociatedWithStream(DataInputStream dataInputStream) {
        if (dataInputStream instanceof NamedDataInputStream) {
            return ((NamedDataInputStream)dataInputStream).inZipFile;
        }
        return false;
    }

    private static NamedDataInputStream locateInZipFile(String string, String string2, boolean bl, boolean bl2) throws ZipException, IOException {
        ZipFile zipFile = new ZipFile(string);
        if (zipFile == null) {
            return null;
        }
        String string3 = bl ? string2.replace('.', '/') + ".class" : string2;
        ZipEntry zipEntry = zipFile.getEntry(string3);
        if (zipEntry == null) {
            zipFile.close();
            zipFile = null;
            return null;
        }
        InputStream inputStream2 = zipFile.getInputStream(zipEntry);
        if (bl2) {
            inputStream2 = new BufferedInputStream(inputStream2);
        }
        return new NamedDataInputStream(inputStream2, string + '(' + string3 + ')', true);
    }
}

