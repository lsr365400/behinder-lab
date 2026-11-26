/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdeps;

import com.sun.tools.jdeps.JdepsTask;
import java.io.PrintWriter;

public class Main {
    public static void main(String ... stringArray) throws Exception {
        JdepsTask jdepsTask = new JdepsTask();
        int n = jdepsTask.run(stringArray);
        System.exit(n);
    }

    public static int run(String[] stringArray, PrintWriter printWriter) {
        JdepsTask jdepsTask = new JdepsTask();
        jdepsTask.setLog(printWriter);
        return jdepsTask.run(stringArray);
    }
}

