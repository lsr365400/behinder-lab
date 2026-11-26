/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.som.cff;

import com.sun.tools.corba.se.idl.som.cff.FileLocator;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Properties;

public abstract class Messages {
    private static final String LTB = "%B";
    private static final char NL = '\n';
    private static final String lineSeparator = System.getProperty("line.separator");
    private static final Properties m = new Properties();
    private static boolean loadNeeded = true;

    private static final synchronized void loadDefaultProperties() {
        if (!loadNeeded) {
            return;
        }
        try {
            m.load(FileLocator.locateLocaleSpecificFileInClassPath("com/sun/tools/corba/se/idl/som/cff/cff.properties"));
        } catch (IOException iOException) {
            // empty catch block
        }
        Messages.fixMessages(m);
        loadNeeded = false;
    }

    private static final void fixMessages(Properties properties) {
        Enumeration enumeration = properties.keys();
        Enumeration enumeration2 = properties.elements();
        while (enumeration.hasMoreElements()) {
            String string = (String)enumeration.nextElement();
            String string2 = (String)enumeration2.nextElement();
            int n = string2.indexOf(LTB);
            boolean bl = false;
            while (n != -1) {
                string2 = n == 0 ? " " + string2.substring(2) : string2.substring(0, n) + " " + string2.substring(n + 2);
                bl = true;
                n = string2.indexOf(LTB);
            }
            int n2 = lineSeparator.length() - 1;
            for (n = 0; n < string2.length(); ++n) {
                if (string2.charAt(n) != '\n') continue;
                string2 = string2.substring(0, n) + lineSeparator + string2.substring(n + 1);
                n += n2;
                bl = true;
            }
            if (!bl) continue;
            properties.put(string, string2);
        }
    }

    public static final synchronized void msgLoad(String string) throws IOException {
        m.load(FileLocator.locateLocaleSpecificFileInClassPath(string));
        Messages.fixMessages(m);
        loadNeeded = false;
    }

    public static final String msg(String string) {
        if (loadNeeded) {
            Messages.loadDefaultProperties();
        }
        String string2 = m.getProperty(string, string);
        return string2;
    }

    public static final String msg(String string, String string2) {
        String string3;
        int n;
        if (loadNeeded) {
            Messages.loadDefaultProperties();
        }
        if ((n = (string3 = m.getProperty(string, string)).indexOf("%1")) >= 0) {
            String string4 = "";
            if (n + 2 < string3.length()) {
                string4 = string3.substring(n + 2);
            }
            return string3.substring(0, n) + string2 + string4;
        }
        string3 = string3 + " " + string2;
        return string3;
    }

    public static final String msg(String string, int n) {
        return Messages.msg(string, String.valueOf(n));
    }

    public static final String msg(String string, String string2, String string3) {
        if (loadNeeded) {
            Messages.loadDefaultProperties();
        }
        String string4 = m.getProperty(string, string);
        String string5 = "";
        int n = string4.indexOf("%1");
        if (n >= 0) {
            if (n + 2 < string4.length()) {
                string5 = string4.substring(n + 2);
            }
            string4 = string4.substring(0, n) + string2 + string5;
        } else {
            string4 = string4 + " " + string2;
        }
        n = string4.indexOf("%2");
        if (n >= 0) {
            string5 = "";
            if (n + 2 < string4.length()) {
                string5 = string4.substring(n + 2);
            }
            string4 = string4.substring(0, n) + string3 + string5;
        } else {
            string4 = string4 + " " + string3;
        }
        return string4;
    }

    public static final String msg(String string, int n, String string2) {
        return Messages.msg(string, String.valueOf(n), string2);
    }

    public static final String msg(String string, String string2, int n) {
        return Messages.msg(string, string2, String.valueOf(n));
    }

    public static final String msg(String string, int n, int n2) {
        return Messages.msg(string, String.valueOf(n), String.valueOf(n2));
    }

    public static final String msg(String string, String string2, String string3, String string4) {
        if (loadNeeded) {
            Messages.loadDefaultProperties();
        }
        String string5 = m.getProperty(string, string);
        string5 = Messages.substituteString(string5, 1, string2);
        string5 = Messages.substituteString(string5, 2, string3);
        string5 = Messages.substituteString(string5, 3, string4);
        return string5;
    }

    private static String substituteString(String string, int n, String string2) {
        String string3 = string;
        String string4 = "%" + n;
        int n2 = string4.length();
        int n3 = string3.indexOf(string4);
        String string5 = "";
        if (n3 >= 0) {
            if (n3 + n2 < string3.length()) {
                string5 = string3.substring(n3 + n2);
            }
            string3 = string3.substring(0, n3) + string2 + string5;
        } else {
            string3 = string3 + " " + string2;
        }
        return string3;
    }
}

