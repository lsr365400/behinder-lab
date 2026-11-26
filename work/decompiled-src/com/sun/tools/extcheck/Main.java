/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.extcheck;

import com.sun.tools.extcheck.ExtCheck;
import java.io.File;

public final class Main {
    public static final String INSUFFICIENT = "Insufficient number of arguments";
    public static final String MISSING = "Missing <jar file> argument";
    public static final String DOES_NOT_EXIST = "Jarfile does not exist: ";
    public static final String EXTRA = "Extra command line argument: ";

    public static void main(String[] stringArray) {
        try {
            Main.realMain(stringArray);
        } catch (Exception exception) {
            System.err.println(exception.getMessage());
            System.exit(-1);
        }
    }

    public static void realMain(String[] stringArray) throws Exception {
        ExtCheck extCheck;
        boolean bl;
        if (stringArray.length < 1) {
            Main.usage(INSUFFICIENT);
        }
        int n = 0;
        boolean bl2 = false;
        if (stringArray[n].equals("-verbose")) {
            bl2 = true;
            if (++n >= stringArray.length) {
                Main.usage(MISSING);
            }
        }
        String string = stringArray[n];
        ++n;
        File file = new File(string);
        if (!file.exists()) {
            Main.usage(DOES_NOT_EXIST + string);
        }
        if (n < stringArray.length) {
            Main.usage(EXTRA + stringArray[n]);
        }
        if (bl = (extCheck = ExtCheck.create(file, bl2)).checkInstalledAgainstTarget()) {
            System.exit(0);
        } else {
            System.exit(1);
        }
    }

    private static void usage(String string) throws Exception {
        throw new Exception(string + "\nUsage: extcheck [-verbose] <jar file>");
    }
}

