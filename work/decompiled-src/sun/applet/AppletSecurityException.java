/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import sun.applet.AppletMessageHandler;

public class AppletSecurityException
extends SecurityException {
    private String key = null;
    private Object[] msgobj = null;
    private static AppletMessageHandler amh = new AppletMessageHandler("appletsecurityexception");

    public AppletSecurityException(String string) {
        super(string);
        this.key = string;
    }

    public AppletSecurityException(String string, String string2) {
        this(string);
        this.msgobj = new Object[1];
        this.msgobj[0] = string2;
    }

    public AppletSecurityException(String string, String string2, String string3) {
        this(string);
        this.msgobj = new Object[2];
        this.msgobj[0] = string2;
        this.msgobj[1] = string3;
    }

    @Override
    public String getLocalizedMessage() {
        if (this.msgobj != null) {
            return amh.getMessage(this.key, this.msgobj);
        }
        return amh.getMessage(this.key);
    }
}

