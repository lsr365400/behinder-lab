/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.server;

import com.sun.tools.hat.internal.model.JavaClass;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.LinkedList;

public class PlatformClasses {
    static String[] names = null;

    public static synchronized String[] getNames() {
        if (names == null) {
            LinkedList<String> linkedList = new LinkedList<String>();
            InputStream inputStream2 = PlatformClasses.class.getResourceAsStream("/com/sun/tools/hat/resources/platform_names.txt");
            if (inputStream2 != null) {
                try {
                    String string;
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream2));
                    while ((string = bufferedReader.readLine()) != null) {
                        if (string.length() <= 0) continue;
                        linkedList.add(string);
                    }
                    bufferedReader.close();
                    inputStream2.close();
                } catch (IOException iOException) {
                    iOException.printStackTrace();
                }
            }
            names = linkedList.toArray(new String[linkedList.size()]);
        }
        return names;
    }

    public static boolean isPlatformClass(JavaClass javaClass) {
        int n;
        if (javaClass.isBootstrap()) {
            return true;
        }
        String string = javaClass.getName();
        if (string.startsWith("[") && (n = string.lastIndexOf(91)) != -1) {
            if (string.charAt(n + 1) != 'L') {
                return true;
            }
            string = string.substring(n + 2);
        }
        String[] stringArray = PlatformClasses.getNames();
        for (int i = 0; i < stringArray.length; ++i) {
            if (!string.startsWith(stringArray[i])) continue;
            return true;
        }
        return false;
    }
}

