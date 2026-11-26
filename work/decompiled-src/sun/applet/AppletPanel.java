/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import java.applet.Applet;
import java.applet.AppletStub;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Frame;
import java.awt.KeyboardFocusManager;
import java.awt.Panel;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.InvocationEvent;
import java.io.File;
import java.io.FilePermission;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.JarURLConnection;
import java.net.SocketPermission;
import java.net.URL;
import java.net.URLConnection;
import java.security.AccessControlContext;
import java.security.AccessControlException;
import java.security.AccessController;
import java.security.CodeSource;
import java.security.Permission;
import java.security.PermissionCollection;
import java.security.Permissions;
import java.security.Policy;
import java.security.PrivilegedAction;
import java.security.ProtectionDomain;
import java.security.cert.Certificate;
import java.util.HashMap;
import java.util.Locale;
import java.util.StringTokenizer;
import java.util.Vector;
import sun.applet.AppletClassLoader;
import sun.applet.AppletEvent;
import sun.applet.AppletEventMulticaster;
import sun.applet.AppletListener;
import sun.applet.AppletMessageHandler;
import sun.applet.AppletObjectInputStream;
import sun.awt.AWTAccessor;
import sun.awt.AppContext;
import sun.awt.EmbeddedFrame;
import sun.awt.SunToolkit;
import sun.misc.MessageUtils;
import sun.misc.PerformanceLogger;
import sun.misc.Queue;
import sun.security.util.SecurityConstants;

public abstract class AppletPanel
extends Panel
implements AppletStub,
Runnable {
    Applet applet;
    protected boolean doInit = true;
    protected AppletClassLoader loader;
    public static final int APPLET_DISPOSE = 0;
    public static final int APPLET_LOAD = 1;
    public static final int APPLET_INIT = 2;
    public static final int APPLET_START = 3;
    public static final int APPLET_STOP = 4;
    public static final int APPLET_DESTROY = 5;
    public static final int APPLET_QUIT = 6;
    public static final int APPLET_ERROR = 7;
    public static final int APPLET_RESIZE = 51234;
    public static final int APPLET_LOADING = 51235;
    public static final int APPLET_LOADING_COMPLETED = 51236;
    protected int status;
    protected Thread handler;
    Dimension defaultAppletSize = new Dimension(10, 10);
    Dimension currentAppletSize = new Dimension(10, 10);
    MessageUtils mu = new MessageUtils();
    Thread loaderThread = null;
    boolean loadAbortRequest = false;
    private static int threadGroupNumber = 0;
    private AppletListener listeners;
    private Queue queue = null;
    private EventQueue appEvtQ = null;
    private static HashMap classloaders = new HashMap();
    private boolean jdk11Applet = false;
    private boolean jdk12Applet = false;
    private static AppletMessageHandler amh = new AppletMessageHandler("appletpanel");

    protected abstract String getCode();

    protected abstract String getJarFiles();

    protected abstract String getSerializedObject();

    @Override
    public abstract int getWidth();

    @Override
    public abstract int getHeight();

    public abstract boolean hasInitialFocus();

    protected void setupAppletAppContext() {
    }

    synchronized void createAppletThread() {
        String string = "applet-" + this.getCode();
        this.loader = this.getClassLoader(this.getCodeBase(), this.getClassLoaderCacheKey());
        this.loader.grab();
        String string2 = this.getParameter("codebase_lookup");
        if (string2 != null && string2.equals("false")) {
            this.loader.setCodebaseLookup(false);
        } else {
            this.loader.setCodebaseLookup(true);
        }
        ThreadGroup threadGroup = this.loader.getThreadGroup();
        this.handler = new Thread(threadGroup, this, "thread " + string);
        AccessController.doPrivileged(new PrivilegedAction(){

            public Object run() {
                AppletPanel.this.handler.setContextClassLoader(AppletPanel.this.loader);
                return null;
            }
        });
        this.handler.start();
    }

    void joinAppletThread() throws InterruptedException {
        if (this.handler != null) {
            this.handler.join();
            this.handler = null;
        }
    }

    void release() {
        if (this.loader != null) {
            this.loader.release();
            this.loader = null;
        }
    }

    public void init() {
        try {
            this.currentAppletSize.width = this.defaultAppletSize.width = this.getWidth();
            this.currentAppletSize.height = this.defaultAppletSize.height = this.getHeight();
        } catch (NumberFormatException numberFormatException) {
            this.status = 7;
            this.showAppletStatus("badattribute.exception");
            this.showAppletLog("badattribute.exception");
            this.showAppletException(numberFormatException);
        }
        this.setLayout(new BorderLayout());
        this.createAppletThread();
    }

    @Override
    public Dimension minimumSize() {
        return new Dimension(this.defaultAppletSize.width, this.defaultAppletSize.height);
    }

    @Override
    public Dimension preferredSize() {
        return new Dimension(this.currentAppletSize.width, this.currentAppletSize.height);
    }

    public synchronized void addAppletListener(AppletListener appletListener) {
        this.listeners = AppletEventMulticaster.add(this.listeners, appletListener);
    }

    public synchronized void removeAppletListener(AppletListener appletListener) {
        this.listeners = AppletEventMulticaster.remove(this.listeners, appletListener);
    }

    public void dispatchAppletEvent(int n, Object object) {
        if (this.listeners != null) {
            AppletEvent appletEvent = new AppletEvent(this, n, object);
            this.listeners.appletStateChanged(appletEvent);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void sendEvent(int n) {
        AppletPanel appletPanel = this;
        synchronized (appletPanel) {
            if (this.queue == null) {
                this.queue = new Queue();
            }
            Integer n2 = n;
            this.queue.enqueue(n2);
            this.notifyAll();
        }
        if (n == 6) {
            try {
                this.joinAppletThread();
            } catch (InterruptedException interruptedException) {
                // empty catch block
            }
            if (this.loader == null) {
                this.loader = this.getClassLoader(this.getCodeBase(), this.getClassLoaderCacheKey());
            }
            this.release();
        }
    }

    synchronized AppletEvent getNextEvent() throws InterruptedException {
        while (this.queue == null || this.queue.isEmpty()) {
            this.wait();
        }
        Integer n = (Integer)this.queue.dequeue();
        return new AppletEvent(this, n, null);
    }

    boolean emptyEventQueue() {
        return this.queue == null || this.queue.isEmpty();
    }

    private void setExceptionStatus(AccessControlException accessControlException) {
        Permission permission = accessControlException.getPermission();
        if (permission instanceof RuntimePermission && permission.getName().startsWith("modifyThread")) {
            if (this.loader == null) {
                this.loader = this.getClassLoader(this.getCodeBase(), this.getClassLoaderCacheKey());
            }
            this.loader.setExceptionStatus();
        }
    }

    @Override
    public void run() {
        Thread thread2 = Thread.currentThread();
        if (thread2 == this.loaderThread) {
            this.runLoader();
            return;
        }
        boolean bl = false;
        while (!bl && !thread2.isInterrupted()) {
            AppletEvent appletEvent;
            try {
                appletEvent = this.getNextEvent();
            } catch (InterruptedException interruptedException) {
                this.showAppletStatus("bail");
                return;
            }
            try {
                switch (appletEvent.getID()) {
                    case 1: {
                        if (!this.okToLoad() || this.loaderThread != null) break;
                        this.setLoaderThread(new Thread(this));
                        this.loaderThread.start();
                        this.loaderThread.join();
                        this.setLoaderThread(null);
                        break;
                    }
                    case 2: {
                        Object object;
                        Panel panel;
                        Font font;
                        if (this.status != 1 && this.status != 5) {
                            this.showAppletStatus("notloaded");
                            break;
                        }
                        this.applet.resize(this.defaultAppletSize);
                        if (this.doInit) {
                            if (PerformanceLogger.loggingEnabled()) {
                                PerformanceLogger.setTime("Applet Init");
                                PerformanceLogger.outputLog();
                            }
                            this.applet.init();
                        }
                        if ((font = this.getFont()) == null || "dialog".equals(font.getFamily().toLowerCase(Locale.ENGLISH)) && font.getSize() == 12 && font.getStyle() == 0) {
                            this.setFont(new Font("Dialog", 0, 12));
                        }
                        this.doInit = true;
                        try {
                            panel = this;
                            object = new Runnable((AppletPanel)panel){
                                final /* synthetic */ AppletPanel val$p;
                                {
                                    this.val$p = appletPanel2;
                                }

                                @Override
                                public void run() {
                                    this.val$p.validate();
                                }
                            };
                            AWTAccessor.getEventQueueAccessor().invokeAndWait(this.applet, (Runnable)object);
                        } catch (InterruptedException interruptedException) {
                        } catch (InvocationTargetException invocationTargetException) {
                            // empty catch block
                        }
                        this.status = 2;
                        this.showAppletStatus("inited");
                        break;
                    }
                    case 3: {
                        Object object;
                        Panel panel;
                        if (this.status != 2 && this.status != 4) {
                            this.showAppletStatus("notinited");
                            break;
                        }
                        this.applet.resize(this.currentAppletSize);
                        this.applet.start();
                        try {
                            panel = this;
                            object = this.applet;
                            Runnable runnable2 = new Runnable((AppletPanel)panel, (Applet)object){
                                final /* synthetic */ AppletPanel val$p;
                                final /* synthetic */ Applet val$a;
                                {
                                    this.val$p = appletPanel2;
                                    this.val$a = applet;
                                }

                                @Override
                                public void run() {
                                    this.val$p.validate();
                                    this.val$a.setVisible(true);
                                    if (AppletPanel.this.hasInitialFocus()) {
                                        AppletPanel.this.setDefaultFocus();
                                    }
                                }
                            };
                            AWTAccessor.getEventQueueAccessor().invokeAndWait(this.applet, runnable2);
                        } catch (InterruptedException interruptedException) {
                        } catch (InvocationTargetException invocationTargetException) {
                            // empty catch block
                        }
                        this.status = 3;
                        this.showAppletStatus("started");
                        break;
                    }
                    case 4: {
                        Object object;
                        Panel panel;
                        if (this.status != 3) {
                            this.showAppletStatus("notstarted");
                            break;
                        }
                        this.status = 4;
                        try {
                            panel = this.applet;
                            object = new Runnable((Applet)panel){
                                final /* synthetic */ Applet val$a;
                                {
                                    this.val$a = applet;
                                }

                                @Override
                                public void run() {
                                    this.val$a.setVisible(false);
                                }
                            };
                            AWTAccessor.getEventQueueAccessor().invokeAndWait(this.applet, (Runnable)object);
                        } catch (InterruptedException interruptedException) {
                        } catch (InvocationTargetException invocationTargetException) {
                            // empty catch block
                        }
                        try {
                            this.applet.stop();
                        } catch (AccessControlException accessControlException) {
                            this.setExceptionStatus(accessControlException);
                            throw accessControlException;
                        }
                        this.showAppletStatus("stopped");
                        break;
                    }
                    case 5: {
                        if (this.status != 4 && this.status != 2) {
                            this.showAppletStatus("notstopped");
                            break;
                        }
                        this.status = 5;
                        try {
                            this.applet.destroy();
                        } catch (AccessControlException accessControlException) {
                            this.setExceptionStatus(accessControlException);
                            throw accessControlException;
                        }
                        this.showAppletStatus("destroyed");
                        break;
                    }
                    case 0: {
                        Object object;
                        Panel panel;
                        if (this.status != 5 && this.status != 1) {
                            this.showAppletStatus("notdestroyed");
                            break;
                        }
                        this.status = 0;
                        try {
                            panel = this.applet;
                            object = new Runnable((Applet)panel){
                                final /* synthetic */ Applet val$a;
                                {
                                    this.val$a = applet;
                                }

                                @Override
                                public void run() {
                                    AppletPanel.this.remove(this.val$a);
                                }
                            };
                            AWTAccessor.getEventQueueAccessor().invokeAndWait(this.applet, (Runnable)object);
                        } catch (InterruptedException interruptedException) {
                        } catch (InvocationTargetException invocationTargetException) {
                            // empty catch block
                        }
                        this.applet = null;
                        this.showAppletStatus("disposed");
                        bl = true;
                        break;
                    }
                    case 6: {
                        return;
                    }
                }
            } catch (Exception exception) {
                this.status = 7;
                if (exception.getMessage() != null) {
                    this.showAppletStatus("exception2", exception.getClass().getName(), exception.getMessage());
                } else {
                    this.showAppletStatus("exception", exception.getClass().getName());
                }
                this.showAppletException(exception);
            } catch (ThreadDeath threadDeath) {
                this.showAppletStatus("death");
                return;
            } catch (Error error) {
                this.status = 7;
                if (error.getMessage() != null) {
                    this.showAppletStatus("error2", error.getClass().getName(), error.getMessage());
                } else {
                    this.showAppletStatus("error", error.getClass().getName());
                }
                this.showAppletException(error);
            }
            this.clearLoadAbortRequest();
        }
    }

    private Component getMostRecentFocusOwnerForWindow(Window window) {
        Method method = (Method)AccessController.doPrivileged(new PrivilegedAction(){

            public Object run() {
                Method method = null;
                try {
                    method = KeyboardFocusManager.class.getDeclaredMethod("getMostRecentFocusOwner", Window.class);
                    method.setAccessible(true);
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
                return method;
            }
        });
        if (method != null) {
            try {
                return (Component)method.invoke(null, window);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }
        return window.getMostRecentFocusOwner();
    }

    private void setDefaultFocus() {
        Component component = null;
        Container container = this.getParent();
        if (container != null) {
            if (container instanceof Window) {
                component = this.getMostRecentFocusOwnerForWindow((Window)container);
                if (component == container || component == null) {
                    component = container.getFocusTraversalPolicy().getInitialComponent((Window)container);
                }
            } else if (container.isFocusCycleRoot()) {
                component = container.getFocusTraversalPolicy().getDefaultComponent(container);
            }
        }
        if (component != null) {
            if (container instanceof EmbeddedFrame) {
                ((EmbeddedFrame)container).synthesizeWindowActivation(true);
            }
            component.requestFocusInWindow();
        }
    }

    private void runLoader() {
        if (this.status != 0) {
            this.showAppletStatus("notdisposed");
            return;
        }
        this.dispatchAppletEvent(51235, null);
        this.status = 1;
        this.loader = this.getClassLoader(this.getCodeBase(), this.getClassLoaderCacheKey());
        String string = this.getCode();
        this.setupAppletAppContext();
        try {
            this.loadJarFiles(this.loader);
            this.applet = this.createApplet(this.loader);
        } catch (ClassNotFoundException classNotFoundException) {
            this.status = 7;
            this.showAppletStatus("notfound", string);
            this.showAppletLog("notfound", string);
            this.showAppletException(classNotFoundException);
            return;
        } catch (InstantiationException instantiationException) {
            this.status = 7;
            this.showAppletStatus("nocreate", string);
            this.showAppletLog("nocreate", string);
            this.showAppletException(instantiationException);
            return;
        } catch (IllegalAccessException illegalAccessException) {
            this.status = 7;
            this.showAppletStatus("noconstruct", string);
            this.showAppletLog("noconstruct", string);
            this.showAppletException(illegalAccessException);
            return;
        } catch (Exception exception) {
            this.status = 7;
            this.showAppletStatus("exception", exception.getMessage());
            this.showAppletException(exception);
            return;
        } catch (ThreadDeath threadDeath) {
            this.status = 7;
            this.showAppletStatus("death");
            return;
        } catch (Error error) {
            this.status = 7;
            this.showAppletStatus("error", error.getMessage());
            this.showAppletException(error);
            return;
        } finally {
            this.dispatchAppletEvent(51236, null);
        }
        if (this.applet != null) {
            this.applet.setStub(this);
            this.applet.hide();
            this.add("Center", this.applet);
            this.showAppletStatus("loaded");
            this.validate();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected Applet createApplet(AppletClassLoader appletClassLoader) throws ClassNotFoundException, IllegalAccessException, IOException, InstantiationException, InterruptedException {
        Object object;
        String string = this.getSerializedObject();
        String string2 = this.getCode();
        if (string2 != null && string != null) {
            System.err.println(amh.getMessage("runloader.err"));
            throw new InstantiationException("Either \"code\" or \"object\" should be specified, but not both.");
        }
        if (string2 == null && string == null) {
            object = "nocode";
            this.status = 7;
            this.showAppletStatus((String)object);
            this.showAppletLog((String)object);
            this.repaint();
        }
        if (string2 != null) {
            this.applet = (Applet)appletClassLoader.loadCode(string2).newInstance();
            this.doInit = true;
        } else {
            object = AccessController.doPrivileged(() -> appletClassLoader.getResourceAsStream(string));
            Throwable throwable = null;
            try (AppletObjectInputStream appletObjectInputStream = new AppletObjectInputStream((InputStream)object, appletClassLoader);){
                this.applet = (Applet)appletObjectInputStream.readObject();
                this.doInit = false;
            } catch (Throwable throwable2) {
                throwable = throwable2;
                throw throwable2;
            } finally {
                if (object != null) {
                    if (throwable != null) {
                        try {
                            ((InputStream)object).close();
                        } catch (Throwable throwable3) {
                            throwable.addSuppressed(throwable3);
                        }
                    } else {
                        ((InputStream)object).close();
                    }
                }
            }
        }
        this.findAppletJDKLevel(this.applet);
        if (Thread.interrupted()) {
            try {
                this.status = 0;
                this.applet = null;
                this.showAppletStatus("death");
            } finally {
                Thread.currentThread().interrupt();
            }
            return null;
        }
        return this.applet;
    }

    protected void loadJarFiles(AppletClassLoader appletClassLoader) throws IOException, InterruptedException {
        String string = this.getJarFiles();
        if (string != null) {
            StringTokenizer stringTokenizer = new StringTokenizer(string, ",", false);
            while (stringTokenizer.hasMoreTokens()) {
                String string2 = stringTokenizer.nextToken().trim();
                try {
                    appletClassLoader.addJar(string2);
                } catch (IllegalArgumentException illegalArgumentException) {}
            }
        }
    }

    protected synchronized void stopLoading() {
        if (this.loaderThread != null) {
            this.loaderThread.interrupt();
        } else {
            this.setLoadAbortRequest();
        }
    }

    protected synchronized boolean okToLoad() {
        return !this.loadAbortRequest;
    }

    protected synchronized void clearLoadAbortRequest() {
        this.loadAbortRequest = false;
    }

    protected synchronized void setLoadAbortRequest() {
        this.loadAbortRequest = true;
    }

    private synchronized void setLoaderThread(Thread thread2) {
        this.loaderThread = thread2;
    }

    @Override
    public boolean isActive() {
        return this.status == 3;
    }

    @Override
    public void appletResize(int n, int n2) {
        Object object;
        this.currentAppletSize.width = n;
        this.currentAppletSize.height = n2;
        Dimension dimension = new Dimension(this.currentAppletSize.width, this.currentAppletSize.height);
        if (this.loader != null && (object = this.loader.getAppContext()) != null) {
            this.appEvtQ = (EventQueue)((AppContext)object).get(AppContext.EVENT_QUEUE_KEY);
        }
        object = this;
        if (this.appEvtQ != null) {
            this.appEvtQ.postEvent(new InvocationEvent((Object)Toolkit.getDefaultToolkit(), new Runnable((AppletPanel)object, dimension){
                final /* synthetic */ AppletPanel val$ap;
                final /* synthetic */ Dimension val$currentSize;
                {
                    this.val$ap = appletPanel2;
                    this.val$currentSize = dimension;
                }

                @Override
                public void run() {
                    if (this.val$ap != null) {
                        this.val$ap.dispatchAppletEvent(51234, this.val$currentSize);
                    }
                }
            }));
        }
    }

    @Override
    public void setBounds(int n, int n2, int n3, int n4) {
        super.setBounds(n, n2, n3, n4);
        this.currentAppletSize.width = n3;
        this.currentAppletSize.height = n4;
    }

    public Applet getApplet() {
        return this.applet;
    }

    protected void showAppletStatus(String string) {
        this.getAppletContext().showStatus(amh.getMessage(string));
    }

    protected void showAppletStatus(String string, Object object) {
        this.getAppletContext().showStatus(amh.getMessage(string, object));
    }

    protected void showAppletStatus(String string, Object object, Object object2) {
        this.getAppletContext().showStatus(amh.getMessage(string, object, object2));
    }

    protected void showAppletLog(String string) {
        System.out.println(amh.getMessage(string));
    }

    protected void showAppletLog(String string, Object object) {
        System.out.println(amh.getMessage(string, object));
    }

    protected void showAppletException(Throwable throwable) {
        throwable.printStackTrace();
        this.repaint();
    }

    public String getClassLoaderCacheKey() {
        return this.getCodeBase().toString();
    }

    public static synchronized void flushClassLoader(String string) {
        classloaders.remove(string);
    }

    public static synchronized void flushClassLoaders() {
        classloaders = new HashMap();
    }

    protected AppletClassLoader createClassLoader(URL uRL) {
        return new AppletClassLoader(uRL);
    }

    synchronized AppletClassLoader getClassLoader(final URL uRL, final String string) {
        AppletClassLoader appletClassLoader = (AppletClassLoader)classloaders.get(string);
        if (appletClassLoader == null) {
            AccessControlContext accessControlContext = this.getAccessControlContext(uRL);
            appletClassLoader = (AppletClassLoader)AccessController.doPrivileged(new PrivilegedAction(){

                /*
                 * WARNING - Removed try catching itself - possible behaviour change.
                 */
                public Object run() {
                    AppletClassLoader appletClassLoader = AppletPanel.this.createClassLoader(uRL);
                    Class<?> clazz = this.getClass();
                    synchronized (clazz) {
                        AppletClassLoader appletClassLoader2 = (AppletClassLoader)classloaders.get(string);
                        if (appletClassLoader2 == null) {
                            classloaders.put(string, appletClassLoader);
                            return appletClassLoader;
                        }
                        return appletClassLoader2;
                    }
                }
            }, accessControlContext);
        }
        return appletClassLoader;
    }

    private AccessControlContext getAccessControlContext(URL uRL) {
        Object object;
        Permission permission;
        PermissionCollection permissionCollection = (PermissionCollection)AccessController.doPrivileged(new PrivilegedAction(){

            public Object run() {
                Policy policy = Policy.getPolicy();
                if (policy != null) {
                    return policy.getPermissions(new CodeSource(null, (Certificate[])null));
                }
                return null;
            }
        });
        if (permissionCollection == null) {
            permissionCollection = new Permissions();
        }
        permissionCollection.add(SecurityConstants.CREATE_CLASSLOADER_PERMISSION);
        URLConnection uRLConnection = null;
        try {
            uRLConnection = uRL.openConnection();
            permission = uRLConnection.getPermission();
        } catch (IOException iOException) {
            permission = null;
        }
        if (permission != null) {
            permissionCollection.add(permission);
        }
        if (permission instanceof FilePermission) {
            object = permission.getName();
            int n = ((String)object).lastIndexOf(File.separatorChar);
            if (n != -1) {
                if (((String)(object = ((String)object).substring(0, n + 1))).endsWith(File.separator)) {
                    object = (String)object + "-";
                }
                permissionCollection.add(new FilePermission((String)object, "read"));
            }
        } else {
            String string;
            object = uRL;
            if (uRLConnection instanceof JarURLConnection) {
                object = ((JarURLConnection)uRLConnection).getJarFileURL();
            }
            if ((string = ((URL)object).getHost()) != null && string.length() > 0) {
                permissionCollection.add(new SocketPermission(string, "connect,accept"));
            }
        }
        object = new ProtectionDomain(new CodeSource(uRL, (Certificate[])null), permissionCollection);
        AccessControlContext accessControlContext = new AccessControlContext(new ProtectionDomain[]{object});
        return accessControlContext;
    }

    public Thread getAppletHandlerThread() {
        return this.handler;
    }

    public int getAppletWidth() {
        return this.currentAppletSize.width;
    }

    public int getAppletHeight() {
        return this.currentAppletSize.height;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void changeFrameAppContext(Frame frame, AppContext appContext) {
        AppContext appContext2 = SunToolkit.targetToAppContext(frame);
        if (appContext2 == appContext) {
            return;
        }
        Class<Window> clazz = Window.class;
        synchronized (Window.class) {
            WeakReference weakReference = null;
            Vector<WeakReference> vector = (Vector<WeakReference>)appContext2.get(Window.class);
            if (vector != null) {
                for (WeakReference weakReference2 : vector) {
                    if (weakReference2.get() != frame) continue;
                    weakReference = weakReference2;
                    break;
                }
                if (weakReference != null) {
                    vector.remove(weakReference);
                }
            }
            SunToolkit.insertTargetMapping(frame, appContext);
            vector = (Vector)appContext.get(Window.class);
            if (vector == null) {
                vector = new Vector<WeakReference>();
                appContext.put(Window.class, vector);
            }
            vector.add(weakReference);
            // ** MonitorExit[var3_3] (shouldn't be in output)
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void findAppletJDKLevel(Applet applet) {
        Class<?> clazz;
        Class<?> clazz2 = clazz = applet.getClass();
        synchronized (clazz2) {
            Boolean bl = this.loader.isJDK11Target(clazz);
            Boolean bl2 = this.loader.isJDK12Target(clazz);
            if (bl != null || bl2 != null) {
                this.jdk11Applet = bl == null ? false : bl;
                this.jdk12Applet = bl2 == null ? false : bl2;
                return;
            }
            String string = clazz.getName();
            string = string.replace('.', '/');
            String string2 = string + ".class";
            byte[] byArray = new byte[8];
            try (InputStream inputStream2 = AccessController.doPrivileged(() -> this.loader.getResourceAsStream(string2));){
                int n = inputStream2.read(byArray, 0, 8);
                if (n != 8) {
                    return;
                }
            } catch (IOException iOException) {
                return;
            }
            int n = this.readShort(byArray, 6);
            if (n < 46) {
                this.jdk11Applet = true;
            } else if (n == 46) {
                this.jdk12Applet = true;
            }
            this.loader.setJDK11Target(clazz, this.jdk11Applet);
            this.loader.setJDK12Target(clazz, this.jdk12Applet);
        }
    }

    protected boolean isJDK11Applet() {
        return this.jdk11Applet;
    }

    protected boolean isJDK12Applet() {
        return this.jdk12Applet;
    }

    private int readShort(byte[] byArray, int n) {
        int n2 = this.readByte(byArray[n]);
        int n3 = this.readByte(byArray[n + 1]);
        return n2 << 8 | n3;
    }

    private int readByte(byte by) {
        return by & 0xFF;
    }
}

