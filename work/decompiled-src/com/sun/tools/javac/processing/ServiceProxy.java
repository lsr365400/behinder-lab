/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.processing;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;

class ServiceProxy {
    private static final String prefix = "META-INF/services/";

    ServiceProxy() {
    }

    private static void fail(Class<?> clazz, String string) throws ServiceConfigurationError {
        throw new ServiceConfigurationError(clazz.getName() + ": " + string);
    }

    private static void fail(Class<?> clazz, URL uRL, int n, String string) throws ServiceConfigurationError {
        ServiceProxy.fail(clazz, uRL + ":" + n + ": " + string);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static boolean parse(Class<?> clazz, URL uRL) throws ServiceConfigurationError {
        InputStream inputStream2 = null;
        BufferedReader bufferedReader = null;
        try {
            String string;
            inputStream2 = uRL.openStream();
            bufferedReader = new BufferedReader(new InputStreamReader(inputStream2, "utf-8"));
            int n = 1;
            while ((string = bufferedReader.readLine()) != null) {
                int n2;
                int n3;
                int n4;
                int n5 = string.indexOf(35);
                if (n5 >= 0) {
                    string = string.substring(0, n5);
                }
                if ((n4 = (string = string.trim()).length()) == 0) continue;
                if (string.indexOf(32) >= 0 || string.indexOf(9) >= 0) {
                    ServiceProxy.fail(clazz, uRL, n, "Illegal configuration-file syntax");
                }
                if (!Character.isJavaIdentifierStart(n3 = string.codePointAt(0))) {
                    ServiceProxy.fail(clazz, uRL, n, "Illegal provider-class name: " + string);
                }
                for (n2 = Character.charCount(n3); n2 < n4; n2 += Character.charCount(n3)) {
                    n3 = string.codePointAt(n2);
                    if (Character.isJavaIdentifierPart(n3) || n3 == 46) continue;
                    ServiceProxy.fail(clazz, uRL, n, "Illegal provider-class name: " + string);
                }
                n2 = 1;
                return n2 != 0;
            }
        } catch (FileNotFoundException fileNotFoundException) {
            boolean bl = false;
            return bl;
        } catch (IOException iOException) {
            ServiceProxy.fail(clazz, ": " + iOException);
        } finally {
            try {
                if (bufferedReader != null) {
                    bufferedReader.close();
                }
            } catch (IOException iOException) {
                ServiceProxy.fail(clazz, ": " + iOException);
            }
            try {
                if (inputStream2 != null) {
                    inputStream2.close();
                }
            } catch (IOException iOException) {
                ServiceProxy.fail(clazz, ": " + iOException);
            }
        }
        return false;
    }

    public static boolean hasService(Class<?> clazz, URL[] uRLArray) throws ServiceConfigurationError {
        for (URL uRL : uRLArray) {
            try {
                String string = prefix + clazz.getName();
                URL uRL2 = new URL(uRL, string);
                boolean bl = ServiceProxy.parse(clazz, uRL2);
                if (!bl) continue;
                return true;
            } catch (MalformedURLException malformedURLException) {
                // empty catch block
            }
        }
        return false;
    }

    static class ServiceConfigurationError
    extends Error {
        static final long serialVersionUID = 7732091036771098303L;

        ServiceConfigurationError(String string) {
            super(string);
        }
    }
}

