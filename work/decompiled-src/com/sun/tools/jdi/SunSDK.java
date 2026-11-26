/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import java.io.File;

class SunSDK {
    SunSDK() {
    }

    static String home() {
        String string;
        File file = new File(System.getProperty("java.home"));
        File file2 = new File(file.getParent());
        File file3 = new File(file2, string = "bin" + File.separator + System.mapLibraryName("jdwp"));
        return file3.exists() ? file2.getAbsolutePath() : null;
    }
}

