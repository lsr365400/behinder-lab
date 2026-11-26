/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.migrate.ldapjdk;

import com.unboundid.ldap.sdk.migrate.ldapjdk.LDAPSocketFactory;
import com.unboundid.util.Debug;
import com.unboundid.util.NotNull;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import javax.net.SocketFactory;

final class LDAPToJavaSocketFactory
extends SocketFactory {
    @NotNull
    private final LDAPSocketFactory f;

    LDAPToJavaSocketFactory(@NotNull LDAPSocketFactory f) {
        this.f = f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    public Socket createSocket(@NotNull String host, int port) throws IOException {
        if (this.f instanceof SocketFactory) {
            LDAPSocketFactory lDAPSocketFactory = this.f;
            synchronized (lDAPSocketFactory) {
                return ((SocketFactory)((Object)this.f)).createSocket(host, port);
            }
        }
        try {
            LDAPSocketFactory lDAPSocketFactory = this.f;
            synchronized (lDAPSocketFactory) {
                return this.f.makeSocket(host, port);
            }
        } catch (Exception e) {
            Debug.debugException(e);
            throw new IOException(null, e);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    public Socket createSocket(@NotNull String host, int port, @NotNull InetAddress localAddress, int localPort) throws IOException {
        if (this.f instanceof SocketFactory) {
            LDAPSocketFactory lDAPSocketFactory = this.f;
            synchronized (lDAPSocketFactory) {
                return ((SocketFactory)((Object)this.f)).createSocket(host, port, localAddress, localPort);
            }
        }
        return this.createSocket(host, port);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    public Socket createSocket(@NotNull InetAddress address, int port) throws IOException {
        if (this.f instanceof SocketFactory) {
            LDAPSocketFactory lDAPSocketFactory = this.f;
            synchronized (lDAPSocketFactory) {
                return ((SocketFactory)((Object)this.f)).createSocket(address, port);
            }
        }
        return this.createSocket(address.getHostAddress(), port);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    public Socket createSocket(@NotNull InetAddress address, int port, @NotNull InetAddress localAddress, int localPort) throws IOException {
        if (this.f instanceof SocketFactory) {
            LDAPSocketFactory lDAPSocketFactory = this.f;
            synchronized (lDAPSocketFactory) {
                return ((SocketFactory)((Object)this.f)).createSocket(address, port, localAddress, localPort);
            }
        }
        return this.createSocket(address.getHostAddress(), port);
    }
}

