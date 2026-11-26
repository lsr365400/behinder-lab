/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import java.awt.Image;
import java.net.URL;
import sun.applet.AppletViewer;
import sun.misc.Ref;

public class AppletResourceLoader {
    public static Image getImage(URL uRL) {
        return AppletViewer.getCachedImage(uRL);
    }

    public static Ref getImageRef(URL uRL) {
        return AppletViewer.getCachedImageRef(uRL);
    }

    public static void flushImages() {
        AppletViewer.flushImageCache();
    }
}

