/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import java.applet.Applet;
import java.applet.AppletContext;
import java.applet.AudioClip;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Label;
import java.awt.Menu;
import java.awt.MenuBar;
import java.awt.MenuItem;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.ObjectOutputStream;
import java.io.PrintStream;
import java.io.Reader;
import java.net.SocketPermission;
import java.net.URL;
import java.net.URLConnection;
import java.security.AccessController;
import java.security.Permission;
import java.security.PrivilegedAction;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Vector;
import javax.print.attribute.HashPrintRequestAttributeSet;
import sun.applet.AppletAudioClip;
import sun.applet.AppletEvent;
import sun.applet.AppletImageRef;
import sun.applet.AppletListener;
import sun.applet.AppletMessageHandler;
import sun.applet.AppletPanel;
import sun.applet.AppletProps;
import sun.applet.AppletSecurity;
import sun.applet.AppletViewerFactory;
import sun.applet.AppletViewerPanel;
import sun.applet.Main;
import sun.applet.StdAppletViewerFactory;
import sun.applet.TextFrame;
import sun.awt.AppContext;
import sun.awt.SunToolkit;
import sun.misc.Ref;

public class AppletViewer
extends Frame
implements AppletContext,
Printable {
    private static String defaultSaveFile = "Applet.ser";
    AppletViewerPanel panel;
    Label label;
    PrintStream statusMsgStream;
    AppletViewerFactory factory;
    private static Map audioClips = new HashMap();
    private static Map imageRefs = new HashMap();
    static Vector appletPanels = new Vector();
    static Hashtable systemParam = new Hashtable();
    static AppletProps props;
    static int c;
    private static int x;
    private static int y;
    private static final int XDELTA = 30;
    private static final int YDELTA = 30;
    static String encoding;
    private static AppletMessageHandler amh;

    public AppletViewer(int n, int n2, URL uRL, Hashtable hashtable, PrintStream printStream, AppletViewerFactory appletViewerFactory) {
        this.factory = appletViewerFactory;
        this.statusMsgStream = printStream;
        this.setTitle(amh.getMessage("tool.title", hashtable.get("code")));
        MenuBar menuBar = appletViewerFactory.getBaseMenuBar();
        Menu menu = new Menu(amh.getMessage("menu.applet"));
        this.addMenuItem(menu, "menuitem.restart");
        this.addMenuItem(menu, "menuitem.reload");
        this.addMenuItem(menu, "menuitem.stop");
        this.addMenuItem(menu, "menuitem.save");
        this.addMenuItem(menu, "menuitem.start");
        this.addMenuItem(menu, "menuitem.clone");
        menu.add(new MenuItem("-"));
        this.addMenuItem(menu, "menuitem.tag");
        this.addMenuItem(menu, "menuitem.info");
        this.addMenuItem(menu, "menuitem.edit").disable();
        this.addMenuItem(menu, "menuitem.encoding");
        menu.add(new MenuItem("-"));
        this.addMenuItem(menu, "menuitem.print");
        menu.add(new MenuItem("-"));
        this.addMenuItem(menu, "menuitem.props");
        menu.add(new MenuItem("-"));
        this.addMenuItem(menu, "menuitem.close");
        if (appletViewerFactory.isStandalone()) {
            this.addMenuItem(menu, "menuitem.quit");
        }
        menuBar.add(menu);
        this.setMenuBar(menuBar);
        this.panel = new AppletViewerPanel(uRL, hashtable);
        this.add("Center", this.panel);
        this.label = new Label(amh.getMessage("label.hello"));
        this.add("South", this.label);
        this.panel.init();
        appletPanels.addElement(this.panel);
        this.pack();
        this.move(n, n2);
        this.setVisible(true);
        WindowAdapter windowAdapter = new WindowAdapter(){

            @Override
            public void windowClosing(WindowEvent windowEvent) {
                AppletViewer.this.appletClose();
            }

            @Override
            public void windowIconified(WindowEvent windowEvent) {
                AppletViewer.this.appletStop();
            }

            @Override
            public void windowDeiconified(WindowEvent windowEvent) {
                AppletViewer.this.appletStart();
            }
        };
        this.addWindowListener(windowAdapter);
        class AppletEventListener
        implements AppletListener {
            final Frame frame;

            public AppletEventListener(Frame frame) {
                this.frame = frame;
            }

            @Override
            public void appletStateChanged(AppletEvent appletEvent) {
                AppletPanel appletPanel = (AppletPanel)appletEvent.getSource();
                switch (appletEvent.getID()) {
                    case 51234: {
                        if (appletPanel == null) break;
                        AppletViewer.this.resize(AppletViewer.this.preferredSize());
                        AppletViewer.this.validate();
                        break;
                    }
                    case 51236: {
                        Applet applet = appletPanel.getApplet();
                        if (applet != null) {
                            AppletPanel.changeFrameAppContext(this.frame, SunToolkit.targetToAppContext(applet));
                            break;
                        }
                        AppletPanel.changeFrameAppContext(this.frame, AppContext.getAppContext());
                        break;
                    }
                }
            }
        }
        this.panel.addAppletListener(new AppletEventListener(this));
        this.showStatus(amh.getMessage("status.start"));
        this.initEventQueue();
    }

    public MenuItem addMenuItem(Menu menu, String string) {
        MenuItem menuItem = new MenuItem(amh.getMessage(string));
        menuItem.addActionListener(new UserActionListener());
        return menu.add(menuItem);
    }

    private void initEventQueue() {
        String string = System.getProperty("appletviewer.send.event");
        if (string == null) {
            this.panel.sendEvent(1);
            this.panel.sendEvent(2);
            this.panel.sendEvent(3);
        } else {
            String[] stringArray = this.splitSeparator(",", string);
            for (int i = 0; i < stringArray.length; ++i) {
                System.out.println("Adding event to queue: " + stringArray[i]);
                if (stringArray[i].equals("dispose")) {
                    this.panel.sendEvent(0);
                    continue;
                }
                if (stringArray[i].equals("load")) {
                    this.panel.sendEvent(1);
                    continue;
                }
                if (stringArray[i].equals("init")) {
                    this.panel.sendEvent(2);
                    continue;
                }
                if (stringArray[i].equals("start")) {
                    this.panel.sendEvent(3);
                    continue;
                }
                if (stringArray[i].equals("stop")) {
                    this.panel.sendEvent(4);
                    continue;
                }
                if (stringArray[i].equals("destroy")) {
                    this.panel.sendEvent(5);
                    continue;
                }
                if (stringArray[i].equals("quit")) {
                    this.panel.sendEvent(6);
                    continue;
                }
                if (stringArray[i].equals("error")) {
                    this.panel.sendEvent(7);
                    continue;
                }
                System.out.println("Unrecognized event name: " + stringArray[i]);
            }
            while (!this.panel.emptyEventQueue()) {
            }
            this.appletSystemExit();
        }
    }

    private String[] splitSeparator(String string, String string2) {
        Vector<String> vector = new Vector<String>();
        int n = 0;
        int n2 = 0;
        while ((n2 = string2.indexOf(string, n)) != -1) {
            vector.addElement(string2.substring(n, n2));
            n = n2 + 1;
        }
        vector.addElement(string2.substring(n));
        Object[] objectArray = new String[vector.size()];
        vector.copyInto(objectArray);
        return objectArray;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public AudioClip getAudioClip(URL uRL) {
        AppletViewer.checkConnect(uRL);
        Map map = audioClips;
        synchronized (map) {
            AudioClip audioClip = (AudioClip)audioClips.get(uRL);
            if (audioClip == null) {
                audioClip = new AppletAudioClip(uRL);
                audioClips.put(uRL, audioClip);
            }
            return audioClip;
        }
    }

    @Override
    public Image getImage(URL uRL) {
        return AppletViewer.getCachedImage(uRL);
    }

    static Image getCachedImage(URL uRL) {
        return (Image)AppletViewer.getCachedImageRef(uRL).get();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Ref getCachedImageRef(URL uRL) {
        Map map = imageRefs;
        synchronized (map) {
            AppletImageRef appletImageRef = (AppletImageRef)imageRefs.get(uRL);
            if (appletImageRef == null) {
                appletImageRef = new AppletImageRef(uRL);
                imageRefs.put(uRL, appletImageRef);
            }
            return appletImageRef;
        }
    }

    static void flushImageCache() {
        imageRefs.clear();
    }

    @Override
    public Applet getApplet(String string) {
        AppletSecurity appletSecurity = (AppletSecurity)System.getSecurityManager();
        string = string.toLowerCase();
        SocketPermission socketPermission = new SocketPermission(this.panel.getCodeBase().getHost(), "connect");
        Enumeration enumeration = appletPanels.elements();
        while (enumeration.hasMoreElements()) {
            SocketPermission socketPermission2;
            AppletPanel appletPanel = (AppletPanel)enumeration.nextElement();
            String string2 = appletPanel.getParameter("name");
            if (string2 != null) {
                string2 = string2.toLowerCase();
            }
            if (!string.equals(string2) || !appletPanel.getDocumentBase().equals(this.panel.getDocumentBase()) || !socketPermission.implies(socketPermission2 = new SocketPermission(appletPanel.getCodeBase().getHost(), "connect"))) continue;
            return appletPanel.applet;
        }
        return null;
    }

    public Enumeration getApplets() {
        AppletSecurity appletSecurity = (AppletSecurity)System.getSecurityManager();
        Vector<Applet> vector = new Vector<Applet>();
        SocketPermission socketPermission = new SocketPermission(this.panel.getCodeBase().getHost(), "connect");
        Enumeration enumeration = appletPanels.elements();
        while (enumeration.hasMoreElements()) {
            SocketPermission socketPermission2;
            AppletPanel appletPanel = (AppletPanel)enumeration.nextElement();
            if (!appletPanel.getDocumentBase().equals(this.panel.getDocumentBase()) || !socketPermission.implies(socketPermission2 = new SocketPermission(appletPanel.getCodeBase().getHost(), "connect"))) continue;
            vector.addElement(appletPanel.applet);
        }
        return vector.elements();
    }

    @Override
    public void showDocument(URL uRL) {
    }

    @Override
    public void showDocument(URL uRL, String string) {
    }

    @Override
    public void showStatus(String string) {
        this.label.setText(string);
    }

    @Override
    public void setStream(String string, InputStream inputStream2) throws IOException {
    }

    @Override
    public InputStream getStream(String string) {
        return null;
    }

    public Iterator getStreamKeys() {
        return null;
    }

    public static void printTag(PrintStream printStream, Hashtable hashtable) {
        String string;
        printStream.print("<applet");
        String string2 = (String)hashtable.get("codebase");
        if (string2 != null) {
            printStream.print(" codebase=\"" + string2 + "\"");
        }
        if ((string2 = (String)hashtable.get("code")) == null) {
            string2 = "applet.class";
        }
        printStream.print(" code=\"" + string2 + "\"");
        string2 = (String)hashtable.get("width");
        if (string2 == null) {
            string2 = "150";
        }
        printStream.print(" width=" + string2);
        string2 = (String)hashtable.get("height");
        if (string2 == null) {
            string2 = "100";
        }
        printStream.print(" height=" + string2);
        string2 = (String)hashtable.get("name");
        if (string2 != null) {
            printStream.print(" name=\"" + string2 + "\"");
        }
        printStream.println(">");
        int n = hashtable.size();
        String[] stringArray = new String[n];
        n = 0;
        Enumeration enumeration = hashtable.keys();
        while (enumeration.hasMoreElements()) {
            int n2;
            string = (String)enumeration.nextElement();
            for (n2 = 0; n2 < n && stringArray[n2].compareTo(string) < 0; ++n2) {
            }
            System.arraycopy(stringArray, n2, stringArray, n2 + 1, n - n2);
            stringArray[n2] = string;
            ++n;
        }
        for (int i = 0; i < n; ++i) {
            string = stringArray[i];
            if (systemParam.get(string) != null) continue;
            printStream.println("<param name=" + string + " value=\"" + hashtable.get(string) + "\">");
        }
        printStream.println("</applet>");
    }

    public void updateAtts() {
        Dimension dimension = this.panel.size();
        Insets insets = this.panel.insets();
        this.panel.atts.put("width", Integer.toString(dimension.width - (insets.left + insets.right)));
        this.panel.atts.put("height", Integer.toString(dimension.height - (insets.top + insets.bottom)));
    }

    void appletRestart() {
        this.panel.sendEvent(4);
        this.panel.sendEvent(5);
        this.panel.sendEvent(2);
        this.panel.sendEvent(3);
    }

    void appletReload() {
        this.panel.sendEvent(4);
        this.panel.sendEvent(5);
        this.panel.sendEvent(0);
        AppletPanel.flushClassLoader(this.panel.getClassLoaderCacheKey());
        try {
            this.panel.joinAppletThread();
            this.panel.release();
        } catch (InterruptedException interruptedException) {
            return;
        }
        this.panel.createAppletThread();
        this.panel.sendEvent(1);
        this.panel.sendEvent(2);
        this.panel.sendEvent(3);
    }

    void appletSave() {
        AccessController.doPrivileged(new PrivilegedAction(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            public Object run() {
                AppletViewer.this.panel.sendEvent(4);
                FileDialog fileDialog = new FileDialog((Frame)AppletViewer.this, amh.getMessage("appletsave.filedialogtitle"), 1);
                fileDialog.setDirectory(System.getProperty("user.dir"));
                fileDialog.setFile(defaultSaveFile);
                fileDialog.show();
                String string = fileDialog.getFile();
                if (string == null) {
                    AppletViewer.this.panel.sendEvent(3);
                    return null;
                }
                String string2 = fileDialog.getDirectory();
                File file = new File(string2, string);
                try (FileOutputStream fileOutputStream = new FileOutputStream(file);
                     BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(fileOutputStream);
                     ObjectOutputStream objectOutputStream = new ObjectOutputStream(bufferedOutputStream);){
                    AppletViewer.this.showStatus(amh.getMessage("appletsave.err1", AppletViewer.this.panel.applet.toString(), file.toString()));
                    objectOutputStream.writeObject(AppletViewer.this.panel.applet);
                } catch (IOException iOException) {
                    System.err.println(amh.getMessage("appletsave.err2", iOException));
                } finally {
                    AppletViewer.this.panel.sendEvent(3);
                }
                return null;
            }
        });
    }

    void appletClone() {
        Point point = this.location();
        this.updateAtts();
        this.factory.createAppletViewer(point.x + 30, point.y + 30, this.panel.documentURL, (Hashtable)this.panel.atts.clone());
    }

    void appletTag() {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        this.updateAtts();
        AppletViewer.printTag(new PrintStream(byteArrayOutputStream), this.panel.atts);
        this.showStatus(amh.getMessage("applettag"));
        Point point = this.location();
        new TextFrame(point.x + 30, point.y + 30, amh.getMessage("applettag.textframe"), byteArrayOutputStream.toString());
    }

    void appletInfo() {
        String string = this.panel.applet.getAppletInfo();
        if (string == null) {
            string = amh.getMessage("appletinfo.applet");
        }
        string = string + "\n\n";
        String[][] stringArray = this.panel.applet.getParameterInfo();
        if (stringArray != null) {
            for (int i = 0; i < stringArray.length; ++i) {
                string = string + stringArray[i][0] + " -- " + stringArray[i][1] + " -- " + stringArray[i][2] + "\n";
            }
        } else {
            string = string + amh.getMessage("appletinfo.param");
        }
        Point point = this.location();
        new TextFrame(point.x + 30, point.y + 30, amh.getMessage("appletinfo.textframe"), string);
    }

    void appletCharacterEncoding() {
        this.showStatus(amh.getMessage("appletencoding", encoding));
    }

    void appletEdit() {
    }

    void appletPrint() {
        PrinterJob printerJob = PrinterJob.getPrinterJob();
        if (printerJob != null) {
            HashPrintRequestAttributeSet hashPrintRequestAttributeSet = new HashPrintRequestAttributeSet();
            if (printerJob.printDialog(hashPrintRequestAttributeSet)) {
                printerJob.setPrintable(this);
                try {
                    printerJob.print(hashPrintRequestAttributeSet);
                    this.statusMsgStream.println(amh.getMessage("appletprint.finish"));
                } catch (PrinterException printerException) {
                    this.statusMsgStream.println(amh.getMessage("appletprint.fail"));
                }
            } else {
                this.statusMsgStream.println(amh.getMessage("appletprint.cancel"));
            }
        } else {
            this.statusMsgStream.println(amh.getMessage("appletprint.fail"));
        }
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int n) {
        if (n > 0) {
            return 1;
        }
        Graphics2D graphics2D = (Graphics2D)graphics;
        graphics2D.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
        this.panel.applet.printAll(graphics);
        return 0;
    }

    public static synchronized void networkProperties() {
        if (props == null) {
            props = new AppletProps();
        }
        props.addNotify();
        props.setVisible(true);
    }

    void appletStart() {
        this.panel.sendEvent(3);
    }

    void appletStop() {
        this.panel.sendEvent(4);
    }

    private void appletShutdown(AppletPanel appletPanel) {
        appletPanel.sendEvent(4);
        appletPanel.sendEvent(5);
        appletPanel.sendEvent(0);
        appletPanel.sendEvent(6);
    }

    void appletClose() {
        final AppletViewerPanel appletViewerPanel = this.panel;
        new Thread(new Runnable(){

            @Override
            public void run() {
                AppletViewer.this.appletShutdown(appletViewerPanel);
                appletPanels.removeElement(appletViewerPanel);
                AppletViewer.this.dispose();
                if (AppletViewer.countApplets() == 0) {
                    AppletViewer.this.appletSystemExit();
                }
            }
        }).start();
    }

    private void appletSystemExit() {
        if (this.factory.isStandalone()) {
            System.exit(0);
        }
    }

    protected void appletQuit() {
        new Thread(new Runnable(){

            @Override
            public void run() {
                Enumeration enumeration = appletPanels.elements();
                while (enumeration.hasMoreElements()) {
                    AppletPanel appletPanel = (AppletPanel)enumeration.nextElement();
                    AppletViewer.this.appletShutdown(appletPanel);
                }
                AppletViewer.this.appletSystemExit();
            }
        }).start();
    }

    public void processUserAction(ActionEvent actionEvent) {
        String string = ((MenuItem)actionEvent.getSource()).getLabel();
        if (amh.getMessage("menuitem.restart").equals(string)) {
            this.appletRestart();
            return;
        }
        if (amh.getMessage("menuitem.reload").equals(string)) {
            this.appletReload();
            return;
        }
        if (amh.getMessage("menuitem.clone").equals(string)) {
            this.appletClone();
            return;
        }
        if (amh.getMessage("menuitem.stop").equals(string)) {
            this.appletStop();
            return;
        }
        if (amh.getMessage("menuitem.save").equals(string)) {
            this.appletSave();
            return;
        }
        if (amh.getMessage("menuitem.start").equals(string)) {
            this.appletStart();
            return;
        }
        if (amh.getMessage("menuitem.tag").equals(string)) {
            this.appletTag();
            return;
        }
        if (amh.getMessage("menuitem.info").equals(string)) {
            this.appletInfo();
            return;
        }
        if (amh.getMessage("menuitem.encoding").equals(string)) {
            this.appletCharacterEncoding();
            return;
        }
        if (amh.getMessage("menuitem.edit").equals(string)) {
            this.appletEdit();
            return;
        }
        if (amh.getMessage("menuitem.print").equals(string)) {
            this.appletPrint();
            return;
        }
        if (amh.getMessage("menuitem.props").equals(string)) {
            AppletViewer.networkProperties();
            return;
        }
        if (amh.getMessage("menuitem.close").equals(string)) {
            this.appletClose();
            return;
        }
        if (this.factory.isStandalone() && amh.getMessage("menuitem.quit").equals(string)) {
            this.appletQuit();
            return;
        }
    }

    public static int countApplets() {
        return appletPanels.size();
    }

    public static void skipSpace(Reader reader) throws IOException {
        while (c >= 0 && (c == 32 || c == 9 || c == 10 || c == 13)) {
            c = reader.read();
        }
    }

    public static String scanIdentifier(Reader reader) throws IOException {
        StringBuffer stringBuffer = new StringBuffer();
        while (c >= 97 && c <= 122 || c >= 65 && c <= 90 || c >= 48 && c <= 57 || c == 95) {
            stringBuffer.append((char)c);
            c = reader.read();
        }
        return stringBuffer.toString();
    }

    public static Hashtable scanTag(Reader reader) throws IOException {
        Hashtable<String, String> hashtable = new Hashtable<String, String>();
        AppletViewer.skipSpace(reader);
        while (c >= 0 && c != 62) {
            String string = AppletViewer.scanIdentifier(reader);
            String string2 = "";
            AppletViewer.skipSpace(reader);
            if (c == 61) {
                int n = -1;
                c = reader.read();
                AppletViewer.skipSpace(reader);
                if (c == 39 || c == 34) {
                    n = c;
                    c = reader.read();
                }
                StringBuffer stringBuffer = new StringBuffer();
                while (c > 0 && (n < 0 && c != 32 && c != 9 && c != 10 && c != 13 && c != 62 || n >= 0 && c != n)) {
                    stringBuffer.append((char)c);
                    c = reader.read();
                }
                if (c == n) {
                    c = reader.read();
                }
                AppletViewer.skipSpace(reader);
                string2 = stringBuffer.toString();
            }
            if (!string2.equals("")) {
                hashtable.put(string.toLowerCase(Locale.ENGLISH), string2);
            }
            while (!(c == 62 || c < 0 || c >= 97 && c <= 122 || c >= 65 && c <= 90 || c >= 48 && c <= 57 || c == 95)) {
                c = reader.read();
            }
        }
        return hashtable;
    }

    private static Reader makeReader(InputStream inputStream2) {
        if (encoding != null) {
            try {
                return new BufferedReader(new InputStreamReader(inputStream2, encoding));
            } catch (IOException iOException) {
                // empty catch block
            }
        }
        InputStreamReader inputStreamReader = new InputStreamReader(inputStream2);
        encoding = inputStreamReader.getEncoding();
        return new BufferedReader(inputStreamReader);
    }

    public static void parse(URL uRL, String string) throws IOException {
        encoding = string;
        AppletViewer.parse(uRL, System.out, new StdAppletViewerFactory());
    }

    public static void parse(URL uRL) throws IOException {
        AppletViewer.parse(uRL, System.out, new StdAppletViewerFactory());
    }

    public static void parse(URL uRL, PrintStream printStream, AppletViewerFactory appletViewerFactory) throws IOException {
        boolean bl = false;
        boolean bl2 = false;
        boolean bl3 = false;
        String string = amh.getMessage("parse.warning.requiresname");
        String string2 = amh.getMessage("parse.warning.paramoutside");
        String string3 = amh.getMessage("parse.warning.applet.requirescode");
        String string4 = amh.getMessage("parse.warning.applet.requiresheight");
        String string5 = amh.getMessage("parse.warning.applet.requireswidth");
        String string6 = amh.getMessage("parse.warning.object.requirescode");
        String string7 = amh.getMessage("parse.warning.object.requiresheight");
        String string8 = amh.getMessage("parse.warning.object.requireswidth");
        String string9 = amh.getMessage("parse.warning.embed.requirescode");
        String string10 = amh.getMessage("parse.warning.embed.requiresheight");
        String string11 = amh.getMessage("parse.warning.embed.requireswidth");
        String string12 = amh.getMessage("parse.warning.appnotLongersupported");
        URLConnection uRLConnection = uRL.openConnection();
        Reader reader = AppletViewer.makeReader(uRLConnection.getInputStream());
        uRL = uRLConnection.getURL();
        int n = 1;
        Hashtable hashtable = null;
        while ((c = reader.read()) != -1) {
            Cloneable cloneable;
            String string13;
            if (c != 60) continue;
            c = reader.read();
            if (c == 47) {
                c = reader.read();
                string13 = AppletViewer.scanIdentifier(reader);
                if (!string13.equalsIgnoreCase("applet") && !string13.equalsIgnoreCase("object") && !string13.equalsIgnoreCase("embed")) continue;
                if (bl2 && hashtable.get("code") == null && hashtable.get("object") == null) {
                    printStream.println(string6);
                    hashtable = null;
                }
                if (hashtable != null) {
                    appletViewerFactory.createAppletViewer(x, y, uRL, hashtable);
                    cloneable = Toolkit.getDefaultToolkit().getScreenSize();
                    if ((x += 30) > ((Dimension)cloneable).width - 300 || (y += 30) > ((Dimension)cloneable).height - 300) {
                        x = 0;
                        y = 2 * n * 30;
                        ++n;
                    }
                }
                hashtable = null;
                bl = false;
                bl2 = false;
                bl3 = false;
                continue;
            }
            string13 = AppletViewer.scanIdentifier(reader);
            if (string13.equalsIgnoreCase("param")) {
                cloneable = AppletViewer.scanTag(reader);
                String string14 = (String)((Hashtable)cloneable).get("name");
                if (string14 == null) {
                    printStream.println(string);
                    continue;
                }
                String string15 = (String)((Hashtable)cloneable).get("value");
                if (string15 == null) {
                    printStream.println(string);
                    continue;
                }
                if (hashtable != null) {
                    hashtable.put(string14.toLowerCase(), string15);
                    continue;
                }
                printStream.println(string2);
                continue;
            }
            if (string13.equalsIgnoreCase("applet")) {
                bl = true;
                hashtable = AppletViewer.scanTag(reader);
                if (hashtable.get("code") == null && hashtable.get("object") == null) {
                    printStream.println(string3);
                    hashtable = null;
                    continue;
                }
                if (hashtable.get("width") == null) {
                    printStream.println(string5);
                    hashtable = null;
                    continue;
                }
                if (hashtable.get("height") != null) continue;
                printStream.println(string4);
                hashtable = null;
                continue;
            }
            if (string13.equalsIgnoreCase("object")) {
                bl2 = true;
                hashtable = AppletViewer.scanTag(reader);
                if (hashtable.get("codebase") != null) {
                    hashtable.remove("codebase");
                }
                if (hashtable.get("width") == null) {
                    printStream.println(string8);
                    hashtable = null;
                    continue;
                }
                if (hashtable.get("height") != null) continue;
                printStream.println(string7);
                hashtable = null;
                continue;
            }
            if (string13.equalsIgnoreCase("embed")) {
                bl3 = true;
                hashtable = AppletViewer.scanTag(reader);
                if (hashtable.get("code") == null && hashtable.get("object") == null) {
                    printStream.println(string9);
                    hashtable = null;
                    continue;
                }
                if (hashtable.get("width") == null) {
                    printStream.println(string11);
                    hashtable = null;
                    continue;
                }
                if (hashtable.get("height") != null) continue;
                printStream.println(string10);
                hashtable = null;
                continue;
            }
            if (!string13.equalsIgnoreCase("app")) continue;
            printStream.println(string12);
            cloneable = AppletViewer.scanTag(reader);
            string13 = (String)((Hashtable)cloneable).get("class");
            if (string13 != null) {
                ((Hashtable)cloneable).remove("class");
                ((Hashtable)cloneable).put("code", string13 + ".class");
            }
            if ((string13 = (String)((Hashtable)cloneable).get("src")) != null) {
                ((Hashtable)cloneable).remove("src");
                ((Hashtable)cloneable).put("codebase", string13);
            }
            if (((Hashtable)cloneable).get("width") == null) {
                ((Hashtable)cloneable).put("width", "100");
            }
            if (((Hashtable)cloneable).get("height") == null) {
                ((Hashtable)cloneable).put("height", "100");
            }
            AppletViewer.printTag(printStream, (Hashtable)cloneable);
            printStream.println();
        }
        reader.close();
    }

    @Deprecated
    public static void main(String[] stringArray) {
        Main.main(stringArray);
    }

    private static void checkConnect(URL uRL) {
        SecurityManager securityManager = System.getSecurityManager();
        if (securityManager != null) {
            try {
                Permission permission = uRL.openConnection().getPermission();
                if (permission != null) {
                    securityManager.checkPermission(permission);
                } else {
                    securityManager.checkConnect(uRL.getHost(), uRL.getPort());
                }
            } catch (IOException iOException) {
                securityManager.checkConnect(uRL.getHost(), uRL.getPort());
            }
        }
    }

    static {
        systemParam.put("codebase", "codebase");
        systemParam.put("code", "code");
        systemParam.put("alt", "alt");
        systemParam.put("width", "width");
        systemParam.put("height", "height");
        systemParam.put("align", "align");
        systemParam.put("vspace", "vspace");
        systemParam.put("hspace", "hspace");
        x = 0;
        y = 0;
        encoding = null;
        amh = new AppletMessageHandler("appletviewer");
    }

    private final class UserActionListener
    implements ActionListener {
        private UserActionListener() {
        }

        @Override
        public void actionPerformed(ActionEvent actionEvent) {
            AppletViewer.this.processUserAction(actionEvent);
        }
    }
}

