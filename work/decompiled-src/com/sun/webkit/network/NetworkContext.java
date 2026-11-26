/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 * 
 * Could not load the following classes:
 *  java.lang.Runtime$Version
 */
package com.sun.webkit.network;

import com.sun.javafx.logging.PlatformLogger;
import com.sun.webkit.WebPage;
import com.sun.webkit.network.ByteBufferPool;
import com.sun.webkit.network.FormDataElement;
import com.sun.webkit.network.HTTP2Loader;
import com.sun.webkit.network.URLLoader;
import com.sun.webkit.network.URLLoaderBase;
import com.sun.webkit.network.URLs;
import com.sun.webkit.network.Util;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.AccessController;
import java.security.Permission;
import java.util.Arrays;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

final class NetworkContext {
    private static final PlatformLogger logger;
    private static final int THREAD_POOL_SIZE = 20;
    private static final long THREAD_POOL_KEEP_ALIVE_TIME = 10000L;
    private static final int DEFAULT_HTTP_MAX_CONNECTIONS = 5;
    private static final int DEFAULT_HTTP2_MAX_CONNECTIONS = 20;
    private static final int BYTE_BUFFER_SIZE = 40960;
    private static final ThreadPoolExecutor threadPool;
    private static final boolean useHTTP2Loader;
    private static final ByteBufferPool byteBufferPool;

    private NetworkContext() {
        throw new AssertionError();
    }

    private static boolean canHandleURL(String string) {
        URL uRL = null;
        try {
            uRL = URLs.newURL(string);
        } catch (MalformedURLException malformedURLException) {
            // empty catch block
        }
        return uRL != null;
    }

    private static URLLoaderBase fwkLoad(WebPage webPage, boolean bl, String string, String string2, String string3, FormDataElement[] formDataElementArray, long l) {
        URLLoaderBase uRLLoaderBase;
        if (logger.isLoggable(PlatformLogger.Level.FINEST)) {
            logger.finest(String.format("webPage: [%s], asynchronous: [%s], url: [%s], method: [%s], formDataElements: %s, data: [0x%016X], headers:%n%s", webPage, bl, string, string2, formDataElementArray != null ? Arrays.asList(formDataElementArray) : "[null]", l, Util.formatHeaders(string3)));
        }
        if (useHTTP2Loader && (uRLLoaderBase = HTTP2Loader.create(webPage, byteBufferPool, bl, string, string2, string3, formDataElementArray, l)) != null) {
            return uRLLoaderBase;
        }
        uRLLoaderBase = new URLLoader(webPage, byteBufferPool, bl, string, string2, string3, formDataElementArray, l);
        if (bl) {
            threadPool.submit((Runnable)((Object)uRLLoaderBase));
            if (logger.isLoggable(PlatformLogger.Level.FINEST)) {
                logger.finest("active count: [{0}], pool size: [{1}], max pool size: [{2}], task count: [{3}], completed task count: [{4}]", threadPool.getActiveCount(), threadPool.getPoolSize(), threadPool.getMaximumPoolSize(), threadPool.getTaskCount(), threadPool.getCompletedTaskCount());
            }
            return uRLLoaderBase;
        }
        ((URLLoader)uRLLoaderBase).run();
        return null;
    }

    private static int fwkGetMaximumHTTPConnectionCountPerHost() {
        int n = AccessController.doPrivileged(() -> Integer.getInteger("http.maxConnections", -1));
        if (useHTTP2Loader) {
            return n >= 0 ? n : 20;
        }
        return n >= 0 ? n : 5;
    }

    static {
        boolean bl;
        logger = PlatformLogger.getLogger(NetworkContext.class.getName());
        threadPool = new ThreadPoolExecutor(20, 20, 10000L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>(), new URLLoaderThreadFactory());
        threadPool.allowCoreThreadTimeOut(true);
        useHTTP2Loader = bl = AccessController.doPrivileged(() -> {
            Runtime.Version version2 = Runtime.Version.parse((String)System.getProperty("java.version"));
            String string = version2.feature() >= 12 ? "true" : "false";
            return Boolean.valueOf(System.getProperty("com.sun.webkit.useHTTP2Loader", string));
        }).booleanValue();
        byteBufferPool = ByteBufferPool.newInstance(40960);
    }

    private static final class URLLoaderThreadFactory
    implements ThreadFactory {
        private final ThreadGroup group;
        private final AtomicInteger index = new AtomicInteger(1);
        private static final Permission modifyThreadGroupPerm = new RuntimePermission("modifyThreadGroup");
        private static final Permission modifyThreadPerm = new RuntimePermission("modifyThread");

        private URLLoaderThreadFactory() {
            SecurityManager securityManager = System.getSecurityManager();
            this.group = securityManager != null ? securityManager.getThreadGroup() : Thread.currentThread().getThreadGroup();
        }

        @Override
        public Thread newThread(Runnable runnable2) {
            return AccessController.doPrivileged(() -> {
                Thread thread2 = new Thread(this.group, runnable2, "URL-Loader-" + this.index.getAndIncrement());
                thread2.setDaemon(true);
                if (thread2.getPriority() != 5) {
                    thread2.setPriority(5);
                }
                return thread2;
            }, null, modifyThreadGroupPerm, modifyThreadPerm);
        }
    }
}

