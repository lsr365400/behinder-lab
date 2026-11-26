/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.native2ascii.resources;

import java.util.ListResourceBundle;

public class MsgNative2ascii
extends ListResourceBundle {
    @Override
    public Object[][] getContents() {
        Object[][] objectArray = new Object[][]{{"err.bad.arg", "-encoding requires argument"}, {"err.cannot.read", "{0} could not be read."}, {"err.cannot.write", "{0} could not be written."}, {"usage", "Usage: native2ascii [-reverse] [-encoding encoding] [inputfile [outputfile]]"}};
        return objectArray;
    }
}

