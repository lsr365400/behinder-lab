/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import java.io.IOException;
import sun.applet.AppletMessageHandler;

public class AppletIOException
extends IOException {
    private String key = null;
    private Object msgobj = null;
    private static AppletMessageHandler amh = new AppletMessageHandler("appletioexception");

    public AppletIOException(String string) {
        super(string);
        this.key = string;
    }

    public AppletIOException(String string, Object object) {
        this(string);
        this.msgobj = object;
    }

    @Override
    public String getLocalizedMessage() {
        if (this.msgobj != null) {
            return amh.getMessage(this.key, this.msgobj);
        }
        return amh.getMessage(this.key);
    }
}

