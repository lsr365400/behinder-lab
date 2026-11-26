/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import javax.net.ssl.SSLSocketFactory;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class SynchronizedSSLSocketFactory
extends SSLSocketFactory {
    @NotNull
    private final SSLSocketFactory factory;

    public SynchronizedSSLSocketFactory(@NotNull SSLSocketFactory factory2) {
        this.factory = factory2;
    }

    @NotNull
    public SSLSocketFactory getWrappedSocketFactory() {
        return this.factory;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    public Socket createSocket(@NotNull String host, int port) throws IOException {
        SSLSocketFactory sSLSocketFactory = this.factory;
        synchronized (sSLSocketFactory) {
            return this.factory.createSocket(host, port);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    public Socket createSocket(@NotNull String host, int port, @NotNull InetAddress localAddress, int localPort) throws IOException {
        SSLSocketFactory sSLSocketFactory = this.factory;
        synchronized (sSLSocketFactory) {
            return this.factory.createSocket(host, port, localAddress, localPort);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    public Socket createSocket(@NotNull InetAddress address, int port) throws IOException {
        SSLSocketFactory sSLSocketFactory = this.factory;
        synchronized (sSLSocketFactory) {
            return this.factory.createSocket(address, port);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    public Socket createSocket(@NotNull InetAddress address, int port, @NotNull InetAddress localAddress, int localPort) throws IOException {
        SSLSocketFactory sSLSocketFactory = this.factory;
        synchronized (sSLSocketFactory) {
            return this.factory.createSocket(address, port, localAddress, localPort);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    public Socket createSocket(@NotNull Socket s, @NotNull String host, int port, boolean autoClose) throws IOException {
        SSLSocketFactory sSLSocketFactory = this.factory;
        synchronized (sSLSocketFactory) {
            return this.factory.createSocket(s, host, port, autoClose);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    public String[] getDefaultCipherSuites() {
        SSLSocketFactory sSLSocketFactory = this.factory;
        synchronized (sSLSocketFactory) {
            return this.factory.getDefaultCipherSuites();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    public String[] getSupportedCipherSuites() {
        SSLSocketFactory sSLSocketFactory = this.factory;
        synchronized (sSLSocketFactory) {
            return this.factory.getSupportedCipherSuites();
        }
    }
}

