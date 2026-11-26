/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import java.awt.MenuBar;
import java.net.URL;
import java.util.Hashtable;
import sun.applet.AppletViewer;
import sun.applet.AppletViewerFactory;

final class StdAppletViewerFactory
implements AppletViewerFactory {
    StdAppletViewerFactory() {
    }

    @Override
    public AppletViewer createAppletViewer(int n, int n2, URL uRL, Hashtable hashtable) {
        return new AppletViewer(n, n2, uRL, hashtable, System.out, this);
    }

    @Override
    public MenuBar getBaseMenuBar() {
        return new MenuBar();
    }

    @Override
    public boolean isStandalone() {
        return true;
    }
}

