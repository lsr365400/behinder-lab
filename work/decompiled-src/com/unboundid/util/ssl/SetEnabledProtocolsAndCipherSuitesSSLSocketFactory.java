/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.ssl;

import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.ssl.SSLUtil;
import com.unboundid.util.ssl.SetEnabledProtocolsAndCipherSuitesSocket;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import javax.net.ssl.SSLSocketFactory;

@InternalUseOnly
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.MOSTLY_THREADSAFE)
final class SetEnabledProtocolsAndCipherSuitesSSLSocketFactory
extends SSLSocketFactory {
    @NotNull
    private final Set<String> cipherSuites;
    @NotNull
    private final Set<String> protocols;
    @NotNull
    private final SSLSocketFactory delegateFactory;

    SetEnabledProtocolsAndCipherSuitesSSLSocketFactory(@NotNull SSLSocketFactory delegateFactory, @NotNull String defaultProtocol, @NotNull Set<String> cipherSuites) {
        this.delegateFactory = delegateFactory;
        this.cipherSuites = cipherSuites;
        this.protocols = defaultProtocol.equalsIgnoreCase("TLSv1.3") ? new HashSet<String>(Arrays.asList("TLSv1.3", "TLSv1.2")) : (defaultProtocol.equalsIgnoreCase("TLSv1.2") ? new HashSet<String>(Collections.singletonList("TLSv1.2")) : (defaultProtocol.equalsIgnoreCase("TLSv1.1") ? new HashSet<String>(Arrays.asList("TLSv1.1", "TLSv1")) : (defaultProtocol.equalsIgnoreCase("TLSv1") ? new HashSet<String>(Collections.singletonList("TLSv1")) : Collections.emptySet())));
    }

    SetEnabledProtocolsAndCipherSuitesSSLSocketFactory(@NotNull SSLSocketFactory delegateFactory, @NotNull Set<String> protocols, @NotNull Set<String> cipherSuites) {
        this.delegateFactory = delegateFactory;
        this.protocols = protocols;
        this.cipherSuites = cipherSuites;
    }

    @Override
    @NotNull
    public Socket createSocket() throws IOException {
        return new SetEnabledProtocolsAndCipherSuitesSocket(this.delegateFactory.createSocket(), this.protocols, this.cipherSuites);
    }

    @Override
    @NotNull
    public Socket createSocket(@NotNull String host, int port) throws IOException {
        Socket createdSocket = this.delegateFactory.createSocket(host, port);
        SSLUtil.applyEnabledSSLProtocols(createdSocket, this.protocols);
        SSLUtil.applyEnabledSSLCipherSuites(createdSocket, this.cipherSuites);
        return createdSocket;
    }

    @Override
    @NotNull
    public Socket createSocket(@NotNull String host, int port, @NotNull InetAddress localHost, int localPort) throws IOException {
        Socket createdSocket = this.delegateFactory.createSocket(host, port, localHost, localPort);
        SSLUtil.applyEnabledSSLProtocols(createdSocket, this.protocols);
        SSLUtil.applyEnabledSSLCipherSuites(createdSocket, this.cipherSuites);
        return createdSocket;
    }

    @Override
    @NotNull
    public Socket createSocket(@NotNull InetAddress host, int port) throws IOException {
        Socket createdSocket = this.delegateFactory.createSocket(host, port);
        SSLUtil.applyEnabledSSLProtocols(createdSocket, this.protocols);
        SSLUtil.applyEnabledSSLCipherSuites(createdSocket, this.cipherSuites);
        return createdSocket;
    }

    @Override
    @NotNull
    public Socket createSocket(@NotNull InetAddress host, int port, @NotNull InetAddress localHost, int localPort) throws IOException {
        Socket createdSocket = this.delegateFactory.createSocket(host, port, localHost, localPort);
        SSLUtil.applyEnabledSSLProtocols(createdSocket, this.protocols);
        SSLUtil.applyEnabledSSLCipherSuites(createdSocket, this.cipherSuites);
        return createdSocket;
    }

    @Override
    @NotNull
    public Socket createSocket(@NotNull Socket s, @NotNull String host, int port, boolean autoClose) throws IOException {
        Socket createdSocket = this.delegateFactory.createSocket(s, host, port, autoClose);
        SSLUtil.applyEnabledSSLProtocols(createdSocket, this.protocols);
        SSLUtil.applyEnabledSSLCipherSuites(createdSocket, this.cipherSuites);
        return createdSocket;
    }

    @Override
    @NotNull
    public String[] getDefaultCipherSuites() {
        return this.delegateFactory.getDefaultCipherSuites();
    }

    @Override
    @NotNull
    public String[] getSupportedCipherSuites() {
        return this.delegateFactory.getSupportedCipherSuites();
    }
}

