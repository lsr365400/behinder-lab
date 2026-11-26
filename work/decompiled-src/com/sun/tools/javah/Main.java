/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javah;

import com.sun.tools.javah.JavahTask;
import java.io.PrintWriter;

public class Main {
    public static void main(String[] stringArray) {
        JavahTask javahTask = new JavahTask();
        int n = javahTask.run(stringArray);
        System.exit(n);
    }

    public static int run(String[] stringArray, PrintWriter printWriter) {
        JavahTask javahTask = new JavahTask();
        javahTask.setLog(printWriter);
        return javahTask.run(stringArray);
    }
}

