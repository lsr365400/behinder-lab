/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.BindRequest;
import com.unboundid.ldap.sdk.DisconnectType;
import com.unboundid.ldap.sdk.ExtendedRequest;
import com.unboundid.ldap.sdk.LDAPConnectionStatistics;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.net.InetAddress;
import javax.net.SocketFactory;
import javax.net.ssl.SSLSession;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public interface LDAPConnectionInfo {
    public boolean isConnected();

    @Nullable
    public SocketFactory getLastUsedSocketFactory();

    @NotNull
    public SocketFactory getSocketFactory();

    @Nullable
    public SSLSession getSSLSession();

    public long getConnectionID();

    @Nullable
    public String getConnectionName();

    @Nullable
    public String getConnectionPoolName();

    @NotNull
    public String getHostPort();

    @Nullable
    public String getConnectedAddress();

    @Nullable
    public String getConnectedIPAddress();

    @Nullable
    public InetAddress getConnectedInetAddress();

    public int getConnectedPort();

    @Nullable
    public StackTraceElement[] getConnectStackTrace();

    @Nullable
    public DisconnectType getDisconnectType();

    @Nullable
    public String getDisconnectMessage();

    @Nullable
    public Throwable getDisconnectCause();

    @Nullable
    public BindRequest getLastBindRequest();

    @Nullable
    public ExtendedRequest getStartTLSRequest();

    public boolean synchronousMode();

    public long getConnectTime();

    public long getLastCommunicationTime();

    @NotNull
    public LDAPConnectionStatistics getConnectionStatistics();

    public int getActiveOperationCount();

    @NotNull
    public String toString();

    public void toString(@NotNull StringBuilder var1);
}

