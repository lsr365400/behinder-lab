/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.tools.javadoc.Start;
import java.io.PrintWriter;

public class Main {
    private Main() {
    }

    public static void main(String ... stringArray) {
        System.exit(Main.execute(stringArray));
    }

    public static int execute(String ... stringArray) {
        Start start = new Start();
        return start.begin(stringArray);
    }

    public static int execute(ClassLoader classLoader, String ... stringArray) {
        Start start = new Start(classLoader);
        return start.begin(stringArray);
    }

    public static int execute(String string, String ... stringArray) {
        Start start = new Start(string);
        return start.begin(stringArray);
    }

    public static int execute(String string, ClassLoader classLoader, String ... stringArray) {
        Start start = new Start(string, classLoader);
        return start.begin(stringArray);
    }

    public static int execute(String string, String string2, String ... stringArray) {
        Start start = new Start(string, string2);
        return start.begin(stringArray);
    }

    public static int execute(String string, String string2, ClassLoader classLoader, String ... stringArray) {
        Start start = new Start(string, string2, classLoader);
        return start.begin(stringArray);
    }

    public static int execute(String string, PrintWriter printWriter, PrintWriter printWriter2, PrintWriter printWriter3, String string2, String ... stringArray) {
        Start start = new Start(string, printWriter, printWriter2, printWriter3, string2);
        return start.begin(stringArray);
    }

    public static int execute(String string, PrintWriter printWriter, PrintWriter printWriter2, PrintWriter printWriter3, String string2, ClassLoader classLoader, String ... stringArray) {
        Start start = new Start(string, printWriter, printWriter2, printWriter3, string2, classLoader);
        return start.begin(stringArray);
    }
}

