/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.jinfo;

import com.sun.tools.attach.VirtualMachine;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import sun.tools.attach.HotSpotVirtualMachine;

public class JInfo {
    public static void main(String[] stringArray) throws Exception {
        int n;
        if (stringArray.length == 0) {
            JInfo.usage(1);
        }
        boolean bl = true;
        String string = stringArray[0];
        if (string.startsWith("-")) {
            if (string.equals("-flags") || string.equals("-sysprops")) {
                if (stringArray.length != 2 && stringArray.length != 3) {
                    JInfo.usage(1);
                }
            } else if (string.equals("-flag")) {
                bl = false;
            } else {
                n = string.equals("-help") || string.equals("-h") ? 0 : 1;
                JInfo.usage(n);
            }
        }
        if (bl) {
            JInfo.runTool(stringArray);
        } else if (stringArray.length == 3) {
            String string2 = stringArray[2];
            String string3 = stringArray[1];
            JInfo.flag(string2, string3);
        } else {
            n = string.equals("-help") || string.equals("-h") ? 0 : 1;
            JInfo.usage(n);
        }
    }

    private static void runTool(String[] stringArray) throws Exception {
        String string = "sun.jvm.hotspot.tools.JInfo";
        Class<?> clazz = JInfo.loadClass(string);
        if (clazz == null) {
            JInfo.usage(1);
        }
        Class[] classArray = new Class[]{String[].class};
        Method method = clazz.getDeclaredMethod("main", classArray);
        Object[] objectArray = new Object[]{stringArray};
        method.invoke(null, objectArray);
    }

    private static Class<?> loadClass(String string) {
        try {
            return Class.forName(string, true, ClassLoader.getSystemClassLoader());
        } catch (Exception exception) {
            return null;
        }
    }

    private static void flag(String string, String string2) throws IOException {
        InputStream inputStream2;
        VirtualMachine virtualMachine = JInfo.attach(string);
        int n = string2.indexOf(61);
        if (n != -1) {
            String string3 = string2.substring(0, n);
            String string4 = string2.substring(n + 1);
            inputStream2 = ((HotSpotVirtualMachine)virtualMachine).setFlag(string3, string4);
        } else {
            char c = string2.charAt(0);
            switch (c) {
                case '+': {
                    String string5 = string2.substring(1);
                    inputStream2 = ((HotSpotVirtualMachine)virtualMachine).setFlag(string5, "1");
                    break;
                }
                case '-': {
                    String string6 = string2.substring(1);
                    inputStream2 = ((HotSpotVirtualMachine)virtualMachine).setFlag(string6, "0");
                    break;
                }
                default: {
                    String string7 = string2;
                    inputStream2 = ((HotSpotVirtualMachine)virtualMachine).printFlag(string7);
                }
            }
        }
        JInfo.drain(virtualMachine, inputStream2);
    }

    private static VirtualMachine attach(String string) {
        try {
            return VirtualMachine.attach(string);
        } catch (Exception exception) {
            String string2 = exception.getMessage();
            if (string2 != null) {
                System.err.println(string + ": " + string2);
            } else {
                exception.printStackTrace();
            }
            System.exit(1);
            return null;
        }
    }

    private static void drain(VirtualMachine virtualMachine, InputStream inputStream2) throws IOException {
        int n;
        byte[] byArray = new byte[256];
        do {
            if ((n = inputStream2.read(byArray)) <= 0) continue;
            String string = new String(byArray, 0, n, "UTF-8");
            System.out.print(string);
        } while (n > 0);
        inputStream2.close();
        virtualMachine.detach();
    }

    private static void usage(int n) {
        Class<?> clazz = JInfo.loadClass("sun.jvm.hotspot.tools.JInfo");
        boolean bl = clazz != null;
        System.err.println("Usage:");
        if (bl) {
            System.err.println("    jinfo [option] <pid>");
            System.err.println("        (to connect to running process)");
            System.err.println("    jinfo [option] <executable <core>");
            System.err.println("        (to connect to a core file)");
            System.err.println("    jinfo [option] [server_id@]<remote server IP or hostname>");
            System.err.println("        (to connect to remote debug server)");
            System.err.println("");
            System.err.println("where <option> is one of:");
            System.err.println("    -flag <name>         to print the value of the named VM flag");
            System.err.println("    -flag [+|-]<name>    to enable or disable the named VM flag");
            System.err.println("    -flag <name>=<value> to set the named VM flag to the given value");
            System.err.println("    -flags               to print VM flags");
            System.err.println("    -sysprops            to print Java system properties");
            System.err.println("    <no option>          to print both of the above");
            System.err.println("    -h | -help           to print this help message");
        } else {
            System.err.println("    jinfo <option> <pid>");
            System.err.println("       (to connect to a running process)");
            System.err.println("");
            System.err.println("where <option> is one of:");
            System.err.println("    -flag <name>         to print the value of the named VM flag");
            System.err.println("    -flag [+|-]<name>    to enable or disable the named VM flag");
            System.err.println("    -flag <name>=<value> to set the named VM flag to the given value");
            System.err.println("    -h | -help           to print this help message");
        }
        System.exit(n);
    }
}

