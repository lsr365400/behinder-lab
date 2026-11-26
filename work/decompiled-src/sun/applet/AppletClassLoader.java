/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.applet;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FilePermission;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLConnection;
import java.security.AccessControlContext;
import java.security.AccessController;
import java.security.CodeSource;
import java.security.Permission;
import java.security.PermissionCollection;
import java.security.PrivilegedAction;
import java.security.PrivilegedActionException;
import java.security.PrivilegedExceptionAction;
import java.security.cert.Certificate;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.NoSuchElementException;
import sun.applet.AppContextCreator;
import sun.applet.AppletMessageHandler;
import sun.applet.AppletThreadGroup;
import sun.awt.AppContext;
import sun.misc.IOUtils;
import sun.net.www.ParseUtil;

public class AppletClassLoader
extends URLClassLoader {
    private URL base;
    private CodeSource codesource;
    private AccessControlContext acc;
    private boolean exceptionStatus = false;
    private final Object threadGroupSynchronizer = new Object();
    private final Object grabReleaseSynchronizer = new Object();
    private boolean codebaseLookup = true;
    private volatile boolean allowRecursiveDirectoryRead = true;
    private Object syncResourceAsStream = new Object();
    private Object syncResourceAsStreamFromJar = new Object();
    private boolean resourceAsStreamInCall = false;
    private boolean resourceAsStreamFromJarInCall = false;
    private AppletThreadGroup threadGroup;
    private AppContext appContext;
    int usageCount = 0;
    private HashMap jdk11AppletInfo = new HashMap();
    private HashMap jdk12AppletInfo = new HashMap();
    private static AppletMessageHandler mh = new AppletMessageHandler("appletclassloader");

    protected AppletClassLoader(URL uRL) {
        super(new URL[0]);
        this.base = uRL;
        this.codesource = new CodeSource(uRL, (Certificate[])null);
        this.acc = AccessController.getContext();
    }

    public void disableRecursiveDirectoryRead() {
        this.allowRecursiveDirectoryRead = false;
    }

    void setCodebaseLookup(boolean bl) {
        this.codebaseLookup = bl;
    }

    URL getBaseURL() {
        return this.base;
    }

    @Override
    public URL[] getURLs() {
        URL[] uRLArray = super.getURLs();
        URL[] uRLArray2 = new URL[uRLArray.length + 1];
        System.arraycopy(uRLArray, 0, uRLArray2, 0, uRLArray.length);
        uRLArray2[uRLArray2.length - 1] = this.base;
        return uRLArray2;
    }

    protected void addJar(String string) throws IOException {
        URL uRL;
        try {
            uRL = new URL(this.base, string);
        } catch (MalformedURLException malformedURLException) {
            throw new IllegalArgumentException("name");
        }
        this.addURL(uRL);
    }

    public synchronized Class loadClass(String string, boolean bl) throws ClassNotFoundException {
        SecurityManager securityManager;
        int n = string.lastIndexOf(46);
        if (n != -1 && (securityManager = System.getSecurityManager()) != null) {
            securityManager.checkPackageAccess(string.substring(0, n));
        }
        try {
            return super.loadClass(string, bl);
        } catch (ClassNotFoundException classNotFoundException) {
            throw classNotFoundException;
        } catch (RuntimeException runtimeException) {
            throw runtimeException;
        } catch (Error error) {
            throw error;
        }
    }

    protected Class findClass(String string) throws ClassNotFoundException {
        int n = string.indexOf(";");
        String string2 = "";
        if (n != -1) {
            string2 = string.substring(n, string.length());
            string = string.substring(0, n);
        }
        try {
            return super.findClass(string);
        } catch (ClassNotFoundException classNotFoundException) {
            if (!this.codebaseLookup) {
                throw new ClassNotFoundException(string);
            }
            String string3 = ParseUtil.encodePath(string.replace('.', '/'), false);
            final String string4 = new StringBuffer(string3).append(".class").append(string2).toString();
            try {
                byte[] byArray = (byte[])AccessController.doPrivileged(new PrivilegedExceptionAction(){

                    public Object run() throws IOException {
                        try {
                            URL uRL = new URL(AppletClassLoader.this.base, string4);
                            if (AppletClassLoader.this.base.getProtocol().equals(uRL.getProtocol()) && AppletClassLoader.this.base.getHost().equals(uRL.getHost()) && AppletClassLoader.this.base.getPort() == uRL.getPort()) {
                                return AppletClassLoader.getBytes(uRL);
                            }
                            return null;
                        } catch (Exception exception) {
                            return null;
                        }
                    }
                }, this.acc);
                if (byArray != null) {
                    return this.defineClass(string, byArray, 0, byArray.length, this.codesource);
                }
                throw new ClassNotFoundException(string);
            } catch (PrivilegedActionException privilegedActionException) {
                throw new ClassNotFoundException(string, privilegedActionException.getException());
            }
        }
    }

    @Override
    protected PermissionCollection getPermissions(CodeSource codeSource) {
        Permission permission;
        PermissionCollection permissionCollection = super.getPermissions(codeSource);
        URL uRL = codeSource.getLocation();
        String string = null;
        try {
            permission = uRL.openConnection().getPermission();
        } catch (IOException iOException) {
            permission = null;
        }
        if (permission instanceof FilePermission) {
            string = permission.getName();
        } else if (permission == null && uRL.getProtocol().equals("file")) {
            string = uRL.getFile().replace('/', File.separatorChar);
            string = ParseUtil.decode(string);
        }
        if (string != null) {
            int n;
            String string2 = string;
            if (!string.endsWith(File.separator) && (n = string.lastIndexOf(File.separatorChar)) != -1) {
                string = string.substring(0, n + 1) + "-";
                permissionCollection.add(new FilePermission(string, "read"));
            }
            File file = new File(string2);
            boolean bl = file.isDirectory();
            if (this.allowRecursiveDirectoryRead && (bl || string2.toLowerCase().endsWith(".jar") || string2.toLowerCase().endsWith(".zip"))) {
                Permission permission2;
                try {
                    permission2 = this.base.openConnection().getPermission();
                } catch (IOException iOException) {
                    permission2 = null;
                }
                if (permission2 instanceof FilePermission) {
                    String string3 = permission2.getName();
                    if (string3.endsWith(File.separator)) {
                        string3 = string3 + "-";
                    }
                    permissionCollection.add(new FilePermission(string3, "read"));
                } else if (permission2 == null && this.base.getProtocol().equals("file")) {
                    String string4 = this.base.getFile().replace('/', File.separatorChar);
                    if ((string4 = ParseUtil.decode(string4)).endsWith(File.separator)) {
                        string4 = string4 + "-";
                    }
                    permissionCollection.add(new FilePermission(string4, "read"));
                }
            }
        }
        return permissionCollection;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static byte[] getBytes(URL uRL) throws IOException {
        byte[] byArray;
        HttpURLConnection httpURLConnection;
        int n;
        URLConnection uRLConnection = uRL.openConnection();
        if (uRLConnection instanceof HttpURLConnection && (n = (httpURLConnection = (HttpURLConnection)uRLConnection).getResponseCode()) >= 400) {
            throw new IOException("open HTTP connection failed.");
        }
        int n2 = uRLConnection.getContentLength();
        try (BufferedInputStream bufferedInputStream = new BufferedInputStream(uRLConnection.getInputStream());){
            byArray = IOUtils.readFully(bufferedInputStream, n2, true);
        }
        return byArray;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public InputStream getResourceAsStream(String string) {
        if (string == null) {
            throw new NullPointerException("name");
        }
        try {
            InputStream inputStream2 = null;
            Object object = this.syncResourceAsStream;
            synchronized (object) {
                this.resourceAsStreamInCall = true;
                inputStream2 = super.getResourceAsStream(string);
                this.resourceAsStreamInCall = false;
            }
            if (this.codebaseLookup && inputStream2 == null) {
                object = new URL(this.base, ParseUtil.encodePath(string, false));
                inputStream2 = ((URL)object).openStream();
            }
            return inputStream2;
        } catch (Exception exception) {
            return null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public InputStream getResourceAsStreamFromJar(String string) {
        if (string == null) {
            throw new NullPointerException("name");
        }
        try {
            InputStream inputStream2 = null;
            Object object = this.syncResourceAsStreamFromJar;
            synchronized (object) {
                this.resourceAsStreamFromJarInCall = true;
                inputStream2 = super.getResourceAsStream(string);
                this.resourceAsStreamFromJarInCall = false;
            }
            return inputStream2;
        } catch (Exception exception) {
            return null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public URL findResource(String string) {
        URL uRL = super.findResource(string);
        if (string.startsWith("META-INF/")) {
            return uRL;
        }
        if (!this.codebaseLookup) {
            return uRL;
        }
        if (uRL == null) {
            boolean bl = false;
            Object object = this.syncResourceAsStreamFromJar;
            synchronized (object) {
                bl = this.resourceAsStreamFromJarInCall;
            }
            if (bl) {
                return null;
            }
            boolean bl2 = false;
            Object object2 = this.syncResourceAsStream;
            synchronized (object2) {
                bl2 = this.resourceAsStreamInCall;
            }
            if (!bl2) {
                try {
                    uRL = new URL(this.base, ParseUtil.encodePath(string, false));
                    if (!this.resourceExists(uRL)) {
                        uRL = null;
                    }
                } catch (Exception exception) {
                    uRL = null;
                }
            }
        }
        return uRL;
    }

    private boolean resourceExists(URL uRL) {
        boolean bl = true;
        try {
            URLConnection uRLConnection = uRL.openConnection();
            if (uRLConnection instanceof HttpURLConnection) {
                HttpURLConnection httpURLConnection = (HttpURLConnection)uRLConnection;
                httpURLConnection.setRequestMethod("HEAD");
                int n = httpURLConnection.getResponseCode();
                if (n == 200) {
                    return true;
                }
                if (n >= 400) {
                    return false;
                }
            } else {
                InputStream inputStream2 = uRLConnection.getInputStream();
                inputStream2.close();
            }
        } catch (Exception exception) {
            bl = false;
        }
        return bl;
    }

    public Enumeration findResources(String string) throws IOException {
        final Enumeration<URL> enumeration = super.findResources(string);
        if (string.startsWith("META-INF/")) {
            return enumeration;
        }
        if (!this.codebaseLookup) {
            return enumeration;
        }
        URL uRL = new URL(this.base, ParseUtil.encodePath(string, false));
        if (!this.resourceExists(uRL)) {
            uRL = null;
        }
        final URL uRL2 = uRL;
        return new Enumeration(){
            private boolean done;

            public Object nextElement() {
                if (!this.done) {
                    if (enumeration.hasMoreElements()) {
                        return enumeration.nextElement();
                    }
                    this.done = true;
                    if (uRL2 != null) {
                        return uRL2;
                    }
                }
                throw new NoSuchElementException();
            }

            @Override
            public boolean hasMoreElements() {
                return !this.done && (enumeration.hasMoreElements() || uRL2 != null);
            }
        };
    }

    Class loadCode(String string) throws ClassNotFoundException {
        string = string.replace('/', '.');
        string = string.replace(File.separatorChar, '.');
        String string2 = null;
        int n = string.indexOf(";");
        if (n != -1) {
            string2 = string.substring(n, string.length());
            string = string.substring(0, n);
        }
        String string3 = string;
        if (string.endsWith(".class") || string.endsWith(".java")) {
            string = string.substring(0, string.lastIndexOf(46));
        }
        try {
            if (string2 != null) {
                string = new StringBuffer(string).append(string2).toString();
            }
            return this.loadClass(string);
        } catch (ClassNotFoundException classNotFoundException) {
            if (string2 != null) {
                string3 = new StringBuffer(string3).append(string2).toString();
            }
            return this.loadClass(string3);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public ThreadGroup getThreadGroup() {
        Object object = this.threadGroupSynchronizer;
        synchronized (object) {
            if (this.threadGroup == null || this.threadGroup.isDestroyed()) {
                AccessController.doPrivileged(new PrivilegedAction(){

                    /*
                     * WARNING - Removed try catching itself - possible behaviour change.
                     */
                    public Object run() {
                        AppletClassLoader.this.threadGroup = new AppletThreadGroup(AppletClassLoader.this.base + "-threadGroup");
                        AppContextCreator appContextCreator = new AppContextCreator(AppletClassLoader.this.threadGroup);
                        appContextCreator.setContextClassLoader(AppletClassLoader.this);
                        appContextCreator.start();
                        try {
                            Object object = appContextCreator.syncObject;
                            synchronized (object) {
                                while (!appContextCreator.created) {
                                    appContextCreator.syncObject.wait();
                                }
                            }
                        } catch (InterruptedException interruptedException) {
                            // empty catch block
                        }
                        AppletClassLoader.this.appContext = appContextCreator.appContext;
                        return null;
                    }
                });
            }
            return this.threadGroup;
        }
    }

    public AppContext getAppContext() {
        return this.appContext;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void grab() {
        Object object = this.grabReleaseSynchronizer;
        synchronized (object) {
            ++this.usageCount;
        }
        this.getThreadGroup();
    }

    protected void setExceptionStatus() {
        this.exceptionStatus = true;
    }

    public boolean getExceptionStatus() {
        return this.exceptionStatus;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected void release() {
        AppContext appContext = null;
        Object object = this.grabReleaseSynchronizer;
        synchronized (object) {
            if (this.usageCount > 1) {
                --this.usageCount;
            } else {
                Object object2 = this.threadGroupSynchronizer;
                synchronized (object2) {
                    appContext = this.resetAppContext();
                }
            }
        }
        if (appContext != null) {
            try {
                appContext.dispose();
            } catch (IllegalThreadStateException illegalThreadStateException) {
                // empty catch block
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected AppContext resetAppContext() {
        AppContext appContext = null;
        Object object = this.threadGroupSynchronizer;
        synchronized (object) {
            appContext = this.appContext;
            this.usageCount = 0;
            this.appContext = null;
            this.threadGroup = null;
        }
        return appContext;
    }

    void setJDK11Target(Class clazz, boolean bl) {
        this.jdk11AppletInfo.put(clazz.toString(), bl);
    }

    void setJDK12Target(Class clazz, boolean bl) {
        this.jdk12AppletInfo.put(clazz.toString(), bl);
    }

    Boolean isJDK11Target(Class clazz) {
        return (Boolean)this.jdk11AppletInfo.get(clazz.toString());
    }

    Boolean isJDK12Target(Class clazz) {
        return (Boolean)this.jdk12AppletInfo.get(clazz.toString());
    }

    private static void printError(String string, Throwable throwable) {
        String string2 = null;
        if (throwable == null) {
            string2 = mh.getMessage("filenotfound", string);
        } else if (throwable instanceof IOException) {
            string2 = mh.getMessage("fileioexception", string);
        } else if (throwable instanceof ClassFormatError) {
            string2 = mh.getMessage("fileformat", string);
        } else if (throwable instanceof ThreadDeath) {
            string2 = mh.getMessage("filedeath", string);
        } else if (throwable instanceof Error) {
            string2 = mh.getMessage("fileerror", throwable.toString(), string);
        }
        if (string2 != null) {
            System.err.println(string2);
        }
    }
}

