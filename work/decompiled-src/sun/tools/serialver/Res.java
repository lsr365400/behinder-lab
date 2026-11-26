/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.serialver;

import java.text.MessageFormat;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

class Res {
    private static ResourceBundle messageRB;

    Res() {
    }

    static void initResource() {
        try {
            messageRB = ResourceBundle.getBundle("sun.tools.serialver.resources.serialver");
        } catch (MissingResourceException missingResourceException) {
            throw new Error("Fatal: Resource for serialver is missing");
        }
    }

    static String getText(String string) {
        return Res.getText(string, null);
    }

    static String getText(String string, String string2) {
        return Res.getText(string, string2, null);
    }

    static String getText(String string, String string2, String string3) {
        return Res.getText(string, string2, string3, null);
    }

    static String getText(String string, String string2, String string3, String string4) {
        if (messageRB == null) {
            Res.initResource();
        }
        try {
            String string5 = messageRB.getString(string);
            return MessageFormat.format(string5, string2, string3, string4);
        } catch (MissingResourceException missingResourceException) {
            throw new Error("Fatal: Resource for serialver is broken. There is no " + string + " key in resource.");
        }
    }
}

