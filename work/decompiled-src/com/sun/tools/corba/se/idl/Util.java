/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.AttributeEntry;
import com.sun.tools.corba.se.idl.ConstEntry;
import com.sun.tools.corba.se.idl.EnumEntry;
import com.sun.tools.corba.se.idl.ExceptionEntry;
import com.sun.tools.corba.se.idl.InterfaceEntry;
import com.sun.tools.corba.se.idl.MethodEntry;
import com.sun.tools.corba.se.idl.ModuleEntry;
import com.sun.tools.corba.se.idl.ParameterEntry;
import com.sun.tools.corba.se.idl.PrimitiveEntry;
import com.sun.tools.corba.se.idl.RepositoryID;
import com.sun.tools.corba.se.idl.SequenceEntry;
import com.sun.tools.corba.se.idl.StringEntry;
import com.sun.tools.corba.se.idl.StructEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.TypedefEntry;
import com.sun.tools.corba.se.idl.UnionEntry;
import com.sun.tools.corba.se.idl.som.cff.FileLocator;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Properties;
import java.util.Vector;

public class Util {
    private static Properties messages = null;
    private static String defaultKey = "default";
    private static Vector msgFiles = new Vector();
    static RepositoryID emptyID;

    public static String getVersion() {
        return Util.getVersion("com/sun/tools/corba/se/idl/idl.prp");
    }

    public static String getVersion(String string) {
        String string2 = "";
        if (messages == null) {
            Vector vector = msgFiles;
            if (string == null || string.equals("")) {
                string = "com/sun/tools/corba/se/idl/idl.prp";
            }
            string = string.replace('/', File.separatorChar);
            Util.registerMessageFile(string);
            string2 = Util.getMessage("Version.product", Util.getMessage("Version.number"));
            msgFiles = vector;
            messages = null;
        } else {
            string2 = Util.getMessage("Version.product", Util.getMessage("Version.number"));
        }
        return string2;
    }

    public static boolean isAttribute(String string, Hashtable hashtable) {
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        return symtabEntry == null ? false : symtabEntry instanceof AttributeEntry;
    }

    public static boolean isConst(String string, Hashtable hashtable) {
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        return symtabEntry == null ? false : symtabEntry instanceof ConstEntry;
    }

    public static boolean isEnum(String string, Hashtable hashtable) {
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        return symtabEntry == null ? false : symtabEntry instanceof EnumEntry;
    }

    public static boolean isException(String string, Hashtable hashtable) {
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        return symtabEntry == null ? false : symtabEntry instanceof ExceptionEntry;
    }

    public static boolean isInterface(String string, Hashtable hashtable) {
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        return symtabEntry == null ? false : symtabEntry instanceof InterfaceEntry;
    }

    public static boolean isMethod(String string, Hashtable hashtable) {
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        return symtabEntry == null ? false : symtabEntry instanceof MethodEntry;
    }

    public static boolean isModule(String string, Hashtable hashtable) {
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        return symtabEntry == null ? false : symtabEntry instanceof ModuleEntry;
    }

    public static boolean isParameter(String string, Hashtable hashtable) {
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        return symtabEntry == null ? false : symtabEntry instanceof ParameterEntry;
    }

    public static boolean isPrimitive(String string, Hashtable hashtable) {
        int n;
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        if (symtabEntry == null && (n = string.indexOf(40)) >= 0) {
            symtabEntry = (SymtabEntry)hashtable.get(string.substring(0, n));
        }
        return symtabEntry == null ? false : symtabEntry instanceof PrimitiveEntry;
    }

    public static boolean isSequence(String string, Hashtable hashtable) {
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        return symtabEntry == null ? false : symtabEntry instanceof SequenceEntry;
    }

    public static boolean isStruct(String string, Hashtable hashtable) {
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        return symtabEntry == null ? false : symtabEntry instanceof StructEntry;
    }

    public static boolean isString(String string, Hashtable hashtable) {
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        return symtabEntry == null ? false : symtabEntry instanceof StringEntry;
    }

    public static boolean isTypedef(String string, Hashtable hashtable) {
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        return symtabEntry == null ? false : symtabEntry instanceof TypedefEntry;
    }

    public static boolean isUnion(String string, Hashtable hashtable) {
        SymtabEntry symtabEntry = (SymtabEntry)hashtable.get(string);
        return symtabEntry == null ? false : symtabEntry instanceof UnionEntry;
    }

    public static String getMessage(String string) {
        String string2;
        if (messages == null) {
            Util.readMessages();
        }
        if ((string2 = messages.getProperty(string)) == null) {
            string2 = Util.getDefaultMessage(string);
        }
        return string2;
    }

    public static String getMessage(String string, String string2) {
        String string3;
        if (messages == null) {
            Util.readMessages();
        }
        if ((string3 = messages.getProperty(string)) == null) {
            string3 = Util.getDefaultMessage(string);
        } else {
            int n = string3.indexOf("%0");
            if (n >= 0) {
                string3 = string3.substring(0, n) + string2 + string3.substring(n + 2);
            }
        }
        return string3;
    }

    public static String getMessage(String string, String[] stringArray) {
        String string2;
        if (messages == null) {
            Util.readMessages();
        }
        if ((string2 = messages.getProperty(string)) == null) {
            string2 = Util.getDefaultMessage(string);
        } else {
            for (int i = 0; i < stringArray.length; ++i) {
                int n = string2.indexOf("%" + i);
                if (n < 0) continue;
                string2 = string2.substring(0, n) + stringArray[i] + string2.substring(n + 2);
            }
        }
        return string2;
    }

    private static String getDefaultMessage(String string) {
        String string2 = messages.getProperty(defaultKey);
        int n = string2.indexOf("%0");
        if (n > 0) {
            string2 = string2.substring(0, n) + string;
        }
        return string2;
    }

    private static void readMessages() {
        messages = new Properties();
        Enumeration enumeration = msgFiles.elements();
        while (enumeration.hasMoreElements()) {
            try {
                DataInputStream dataInputStream = FileLocator.locateLocaleSpecificFileInClassPath((String)enumeration.nextElement());
                messages.load(dataInputStream);
            } catch (IOException iOException) {}
        }
        if (messages.size() == 0) {
            messages.put(defaultKey, "Error reading Messages File.");
        }
    }

    public static void registerMessageFile(String string) {
        if (string != null) {
            if (messages == null) {
                msgFiles.addElement(string);
            } else {
                try {
                    DataInputStream dataInputStream = FileLocator.locateLocaleSpecificFileInClassPath(string);
                    messages.load(dataInputStream);
                } catch (IOException iOException) {
                    // empty catch block
                }
            }
        }
    }

    public static String capitalize(String string) {
        String string2 = new String(string.substring(0, 1));
        string2 = string2.toUpperCase();
        return string2 + string.substring(1);
    }

    public static String getAbsolutePath(String string, Vector vector) throws FileNotFoundException {
        String string2 = null;
        File file = new File(string);
        if (file.canRead()) {
            string2 = file.getAbsolutePath();
        } else {
            String string3 = null;
            Enumeration enumeration = vector.elements();
            while (!file.canRead() && enumeration.hasMoreElements()) {
                string3 = (String)enumeration.nextElement() + File.separatorChar + string;
                file = new File(string3);
            }
            if (file.canRead()) {
                string2 = file.getPath();
            } else {
                throw new FileNotFoundException(string);
            }
        }
        return string2;
    }

    public static float absDelta(float f, float f2) {
        double d = f - f2;
        return (float)(d < 0.0 ? d * -1.0 : d);
    }

    static {
        msgFiles.addElement("com/sun/tools/corba/se/idl/idl.prp");
        emptyID = new RepositoryID();
    }
}

