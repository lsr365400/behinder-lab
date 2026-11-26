/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.newrmic;

import java.text.MessageFormat;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public final class Resources {
    private static ResourceBundle resources = null;
    private static ResourceBundle resourcesExt = null;

    private Resources() {
        throw new AssertionError();
    }

    public static String getText(String string, String ... stringArray) {
        String string2 = Resources.getString(string);
        if (string2 == null) {
            string2 = "missing resource key: key = \"" + string + "\", arguments = \"{0}\", \"{1}\", \"{2}\"";
        }
        return MessageFormat.format(string2, stringArray);
    }

    private static String getString(String string) {
        if (resourcesExt != null) {
            try {
                return resourcesExt.getString(string);
            } catch (MissingResourceException missingResourceException) {
                // empty catch block
            }
        }
        if (resources != null) {
            try {
                return resources.getString(string);
            } catch (MissingResourceException missingResourceException) {
                return null;
            }
        }
        return "missing resource bundle: key = \"" + string + "\", arguments = \"{0}\", \"{1}\", \"{2}\"";
    }

    static {
        try {
            resources = ResourceBundle.getBundle("sun.rmi.rmic.resources.rmic");
        } catch (MissingResourceException missingResourceException) {
            // empty catch block
        }
        try {
            resourcesExt = ResourceBundle.getBundle("sun.rmi.rmic.resources.rmicext");
        } catch (MissingResourceException missingResourceException) {
            // empty catch block
        }
    }
}

