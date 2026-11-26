/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import java.awt.Image;
import java.awt.Toolkit;
import java.net.URL;
import sun.awt.image.URLImageSource;
import sun.misc.Ref;

class AppletImageRef
extends Ref {
    URL url;

    AppletImageRef(URL uRL) {
        this.url = uRL;
    }

    @Override
    public void flush() {
        super.flush();
    }

    @Override
    public Object reconstitute() {
        Image image = Toolkit.getDefaultToolkit().createImage(new URLImageSource(this.url));
        return image;
    }
}

