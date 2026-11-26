/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javap;

import com.sun.tools.javap.JavapTask;
import java.io.PrintWriter;

public class Main {
    public static void main(String[] stringArray) {
        JavapTask javapTask = new JavapTask();
        int n = javapTask.run(stringArray);
        System.exit(n);
    }

    public static int run(String[] stringArray, PrintWriter printWriter) {
        JavapTask javapTask = new JavapTask();
        javapTask.setLog(printWriter);
        return javapTask.run(stringArray);
    }
}

