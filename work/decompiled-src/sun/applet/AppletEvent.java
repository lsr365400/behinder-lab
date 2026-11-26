/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import java.util.EventObject;

public class AppletEvent
extends EventObject {
    private Object arg;
    private int id;

    public AppletEvent(Object object, int n, Object object2) {
        super(object);
        this.arg = object2;
        this.id = n;
    }

    public int getID() {
        return this.id;
    }

    public Object getArgument() {
        return this.arg;
    }

    @Override
    public String toString() {
        String string = this.getClass().getName() + "[source=" + this.source + " + id=" + this.id;
        if (this.arg != null) {
            string = string + " + arg=" + this.arg;
        }
        string = string + " ]";
        return string;
    }
}

