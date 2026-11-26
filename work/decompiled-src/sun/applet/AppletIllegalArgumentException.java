/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import sun.applet.AppletMessageHandler;

public class AppletIllegalArgumentException
extends IllegalArgumentException {
    private String key = null;
    private static AppletMessageHandler amh = new AppletMessageHandler("appletillegalargumentexception");

    public AppletIllegalArgumentException(String string) {
        super(string);
        this.key = string;
    }

    @Override
    public String getLocalizedMessage() {
        return amh.getMessage(this.key);
    }
}

