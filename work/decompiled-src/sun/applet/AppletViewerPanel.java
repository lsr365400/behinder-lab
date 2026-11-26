/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import java.applet.AppletContext;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Hashtable;
import sun.applet.AppletPanel;

class AppletViewerPanel
extends AppletPanel {
    static boolean debug = false;
    URL documentURL;
    URL baseURL;
    Hashtable atts;
    private static final long serialVersionUID = 8890989370785545619L;

    AppletViewerPanel(URL uRL, Hashtable hashtable) {
        String string;
        int n;
        this.documentURL = uRL;
        this.atts = hashtable;
        String string2 = this.getParameter("codebase");
        if (string2 != null) {
            if (!string2.endsWith("/")) {
                string2 = string2 + "/";
            }
            try {
                this.baseURL = new URL(uRL, string2);
            } catch (MalformedURLException malformedURLException) {
                // empty catch block
            }
        }
        if (this.baseURL == null && (n = (string = uRL.getFile()).lastIndexOf(47)) >= 0 && n < string.length() - 1) {
            try {
                this.baseURL = new URL(uRL, string.substring(0, n + 1));
            } catch (MalformedURLException malformedURLException) {
                // empty catch block
            }
        }
        if (this.baseURL == null) {
            this.baseURL = uRL;
        }
    }

    @Override
    public String getParameter(String string) {
        return (String)this.atts.get(string.toLowerCase());
    }

    @Override
    public URL getDocumentBase() {
        return this.documentURL;
    }

    @Override
    public URL getCodeBase() {
        return this.baseURL;
    }

    @Override
    public int getWidth() {
        String string = this.getParameter("width");
        if (string != null) {
            return Integer.valueOf(string);
        }
        return 0;
    }

    @Override
    public int getHeight() {
        String string = this.getParameter("height");
        if (string != null) {
            return Integer.valueOf(string);
        }
        return 0;
    }

    @Override
    public boolean hasInitialFocus() {
        if (this.isJDK11Applet() || this.isJDK12Applet()) {
            return false;
        }
        String string = this.getParameter("initial_focus");
        return string == null || !string.toLowerCase().equals("false");
    }

    @Override
    public String getCode() {
        return this.getParameter("code");
    }

    @Override
    public String getJarFiles() {
        return this.getParameter("archive");
    }

    @Override
    public String getSerializedObject() {
        return this.getParameter("object");
    }

    @Override
    public AppletContext getAppletContext() {
        return (AppletContext)((Object)this.getParent());
    }

    static void debug(String string) {
        if (debug) {
            System.err.println("AppletViewerPanel:::" + string);
        }
    }

    static void debug(String string, Throwable throwable) {
        if (debug) {
            throwable.printStackTrace();
            AppletViewerPanel.debug(string);
        }
    }
}

