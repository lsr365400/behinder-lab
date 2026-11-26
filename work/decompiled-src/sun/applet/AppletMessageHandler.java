/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import java.text.MessageFormat;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

class AppletMessageHandler {
    private static ResourceBundle rb;
    private String baseKey = null;

    AppletMessageHandler(String string) {
        this.baseKey = string;
    }

    String getMessage(String string) {
        return rb.getString(this.getQualifiedKey(string));
    }

    String getMessage(String string, Object object) {
        String string2 = rb.getString(this.getQualifiedKey(string));
        MessageFormat messageFormat = new MessageFormat(string2);
        Object[] objectArray = new Object[1];
        if (object == null) {
            object = "null";
        }
        objectArray[0] = object;
        return messageFormat.format(objectArray);
    }

    String getMessage(String string, Object object, Object object2) {
        String string2 = rb.getString(this.getQualifiedKey(string));
        MessageFormat messageFormat = new MessageFormat(string2);
        Object[] objectArray = new Object[2];
        if (object == null) {
            object = "null";
        }
        if (object2 == null) {
            object2 = "null";
        }
        objectArray[0] = object;
        objectArray[1] = object2;
        return messageFormat.format(objectArray);
    }

    String getMessage(String string, Object object, Object object2, Object object3) {
        String string2 = rb.getString(this.getQualifiedKey(string));
        MessageFormat messageFormat = new MessageFormat(string2);
        Object[] objectArray = new Object[3];
        if (object == null) {
            object = "null";
        }
        if (object2 == null) {
            object2 = "null";
        }
        if (object3 == null) {
            object3 = "null";
        }
        objectArray[0] = object;
        objectArray[1] = object2;
        objectArray[2] = object3;
        return messageFormat.format(objectArray);
    }

    String getMessage(String string, Object[] objectArray) {
        String string2 = rb.getString(this.getQualifiedKey(string));
        MessageFormat messageFormat = new MessageFormat(string2);
        return messageFormat.format(objectArray);
    }

    String getQualifiedKey(String string) {
        return this.baseKey + "." + string;
    }

    static {
        try {
            rb = ResourceBundle.getBundle("sun.applet.resources.MsgAppletViewer");
        } catch (MissingResourceException missingResourceException) {
            System.out.println(missingResourceException.getMessage());
            System.exit(1);
        }
    }
}

