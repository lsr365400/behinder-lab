/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac;

import java.io.PrintWriter;
import jdk.Exported;

@Exported
public class Main {
    public static void main(String[] stringArray) throws Exception {
        System.exit(Main.compile(stringArray));
    }

    public static int compile(String[] stringArray) {
        com.sun.tools.javac.main.Main main = new com.sun.tools.javac.main.Main("javac");
        return main.compile((String[])stringArray).exitCode;
    }

    public static int compile(String[] stringArray, PrintWriter printWriter) {
        com.sun.tools.javac.main.Main main = new com.sun.tools.javac.main.Main("javac", printWriter);
        return main.compile((String[])stringArray).exitCode;
    }
}

