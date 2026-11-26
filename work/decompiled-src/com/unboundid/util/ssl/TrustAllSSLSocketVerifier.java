/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.ssl;

import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.ssl.SSLSocketVerifier;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class TrustAllSSLSocketVerifier
extends SSLSocketVerifier
implements HostnameVerifier {
    @NotNull
    private static final TrustAllSSLSocketVerifier INSTANCE = new TrustAllSSLSocketVerifier();

    private TrustAllSSLSocketVerifier() {
    }

    @NotNull
    public static TrustAllSSLSocketVerifier getInstance() {
        return INSTANCE;
    }

    @Override
    public void verifySSLSocket(@NotNull String host, int port, @NotNull SSLSocket sslSocket) throws LDAPException {
    }

    @Override
    public boolean verify(@NotNull String hostname, @NotNull SSLSession session) {
        return true;
    }
}

