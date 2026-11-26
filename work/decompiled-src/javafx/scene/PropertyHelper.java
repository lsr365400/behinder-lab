/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.scene;

import java.security.AccessController;

class PropertyHelper {
    PropertyHelper() {
    }

    static boolean getBooleanProperty(String string) {
        try {
            boolean bl = AccessController.doPrivileged(() -> {
                String string2 = System.getProperty(string);
                return "true".equals(string2.toLowerCase());
            });
            return bl;
        } catch (Exception exception) {
            return false;
        }
    }
}

