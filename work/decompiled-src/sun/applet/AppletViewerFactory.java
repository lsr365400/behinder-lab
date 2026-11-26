/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import java.awt.MenuBar;
import java.net.URL;
import java.util.Hashtable;
import sun.applet.AppletViewer;

public interface AppletViewerFactory {
    public AppletViewer createAppletViewer(int var1, int var2, URL var3, Hashtable var4);

    public MenuBar getBaseMenuBar();

    public boolean isStandalone();
}

