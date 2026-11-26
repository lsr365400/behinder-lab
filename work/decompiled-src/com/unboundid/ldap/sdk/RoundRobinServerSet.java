/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.BindRequest;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPConnectionOptions;
import com.unboundid.ldap.sdk.LDAPConnectionPoolHealthCheck;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.PostConnectProcessor;
import com.unboundid.ldap.sdk.ServerSet;
import com.unboundid.ldap.sdk.ServerSetBlacklistManager;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ObjectPair;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import javax.net.SocketFactory;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class RoundRobinServerSet
extends ServerSet {
    @NotNull
    static final String PROPERTY_DEFAULT_BLACKLIST_CHECK_INTERVAL_MILLIS = RoundRobinServerSet.class.getName() + ".defaultBlacklistCheckIntervalMillis";
    @NotNull
    private final AtomicLong nextSlotCounter;
    @Nullable
    private final BindRequest bindRequest;
    @NotNull
    private final int[] ports;
    @NotNull
    private final LDAPConnectionOptions connectionOptions;
    @Nullable
    private final PostConnectProcessor postConnectProcessor;
    @Nullable
    private final ServerSetBlacklistManager blacklistManager;
    @NotNull
    private final SocketFactory socketFactory;
    @NotNull
    private final String[] addresses;

    public RoundRobinServerSet(@NotNull String[] addresses, @NotNull int[] ports) {
        this(addresses, ports, null, null);
    }

    public RoundRobinServerSet(@NotNull String[] addresses, @NotNull int[] ports, @Nullable LDAPConnectionOptions connectionOptions) {
        this(addresses, ports, null, connectionOptions);
    }

    public RoundRobinServerSet(@NotNull String[] addresses, @NotNull int[] ports, @Nullable SocketFactory socketFactory) {
        this(addresses, ports, socketFactory, null);
    }

    public RoundRobinServerSet(@NotNull String[] addresses, @NotNull int[] ports, @Nullable SocketFactory socketFactory, @Nullable LDAPConnectionOptions connectionOptions) {
        this(addresses, ports, socketFactory, connectionOptions, null, null);
    }

    public RoundRobinServerSet(@NotNull String[] addresses, @NotNull int[] ports, @Nullable SocketFactory socketFactory, @Nullable LDAPConnectionOptions connectionOptions, @Nullable BindRequest bindRequest, @Nullable PostConnectProcessor postConnectProcessor) {
        this(addresses, ports, socketFactory, connectionOptions, bindRequest, postConnectProcessor, RoundRobinServerSet.getDefaultBlacklistCheckIntervalMillis());
    }

    public RoundRobinServerSet(@NotNull String[] addresses, @NotNull int[] ports, @Nullable SocketFactory socketFactory, @Nullable LDAPConnectionOptions connectionOptions, @Nullable BindRequest bindRequest, @Nullable PostConnectProcessor postConnectProcessor, long blacklistCheckIntervalMillis) {
        Validator.ensureNotNull(addresses, ports);
        Validator.ensureTrue(addresses.length > 0, "RoundRobinServerSet.addresses must not be empty.");
        Validator.ensureTrue(addresses.length == ports.length, "RoundRobinServerSet addresses and ports arrays must be the same size.");
        this.addresses = addresses;
        this.ports = ports;
        this.bindRequest = bindRequest;
        this.postConnectProcessor = postConnectProcessor;
        this.socketFactory = socketFactory == null ? SocketFactory.getDefault() : socketFactory;
        this.connectionOptions = connectionOptions == null ? new LDAPConnectionOptions() : connectionOptions;
        this.nextSlotCounter = new AtomicLong(0L);
        this.blacklistManager = blacklistCheckIntervalMillis > 0L ? new ServerSetBlacklistManager(this, socketFactory, connectionOptions, bindRequest, postConnectProcessor, blacklistCheckIntervalMillis) : null;
    }

    private static long getDefaultBlacklistCheckIntervalMillis() {
        String propertyValue = StaticUtils.getSystemProperty(PROPERTY_DEFAULT_BLACKLIST_CHECK_INTERVAL_MILLIS);
        if (propertyValue != null) {
            try {
                return Long.parseLong(propertyValue);
            } catch (Exception e) {
                Debug.debugException(e);
            }
        }
        return 30000L;
    }

    @NotNull
    public String[] getAddresses() {
        return this.addresses;
    }

    @NotNull
    public int[] getPorts() {
        return this.ports;
    }

    @NotNull
    public SocketFactory getSocketFactory() {
        return this.socketFactory;
    }

    @NotNull
    public LDAPConnectionOptions getConnectionOptions() {
        return this.connectionOptions;
    }

    @Override
    public boolean includesAuthentication() {
        return this.bindRequest != null;
    }

    @Override
    public boolean includesPostConnectProcessing() {
        return this.postConnectProcessor != null;
    }

    @Override
    @NotNull
    public LDAPConnection getConnection() throws LDAPException {
        return this.getConnection(null);
    }

    @Override
    @NotNull
    public LDAPConnection getConnection(@Nullable LDAPConnectionPoolHealthCheck healthCheck) throws LDAPException {
        int i;
        int[] blacklistedPorts;
        String[] blacklistedAddresses;
        int[] nonBlacklistedPorts;
        String[] nonBlacklistedAddresses;
        if (this.blacklistManager == null || this.blacklistManager.isEmpty()) {
            nonBlacklistedAddresses = this.addresses;
            nonBlacklistedPorts = this.ports;
            blacklistedAddresses = StaticUtils.NO_STRINGS;
            blacklistedPorts = StaticUtils.NO_INTS;
        } else {
            int i2;
            Set<ObjectPair<String, Integer>> blacklistedHostPorts = this.blacklistManager.getBlacklistedServers();
            ArrayList<String> nonBLAddresses = new ArrayList<String>(this.addresses.length);
            ArrayList<Integer> nonBLPorts = new ArrayList<Integer>(this.addresses.length);
            ArrayList<String> blAddresses = new ArrayList<String>(this.addresses.length);
            ArrayList<Integer> blPorts = new ArrayList<Integer>(this.addresses.length);
            for (i2 = 0; i2 < this.addresses.length; ++i2) {
                ObjectPair<String, Integer> hostPort = new ObjectPair<String, Integer>(this.addresses[i2], this.ports[i2]);
                if (blacklistedHostPorts.contains(hostPort)) {
                    blAddresses.add(this.addresses[i2]);
                    blPorts.add(this.ports[i2]);
                    continue;
                }
                nonBLAddresses.add(this.addresses[i2]);
                nonBLPorts.add(this.ports[i2]);
            }
            nonBlacklistedAddresses = new String[nonBLAddresses.size()];
            nonBlacklistedPorts = new int[nonBlacklistedAddresses.length];
            for (i2 = 0; i2 < nonBlacklistedAddresses.length; ++i2) {
                nonBlacklistedAddresses[i2] = (String)nonBLAddresses.get(i2);
                nonBlacklistedPorts[i2] = (Integer)nonBLPorts.get(i2);
            }
            blacklistedAddresses = new String[blAddresses.size()];
            blacklistedPorts = new int[blacklistedAddresses.length];
            for (i2 = 0; i2 < blacklistedAddresses.length; ++i2) {
                blacklistedAddresses[i2] = (String)blAddresses.get(i2);
                blacklistedPorts[i2] = (Integer)blPorts.get(i2);
            }
        }
        long counterValue = this.nextSlotCounter.getAndIncrement();
        LDAPException lastException = null;
        for (i = 0; i < nonBlacklistedAddresses.length; ++i) {
            int slotNumber = (int)((counterValue + (long)i) % (long)nonBlacklistedAddresses.length);
            String address = nonBlacklistedAddresses[slotNumber];
            int port = nonBlacklistedPorts[slotNumber];
            try {
                LDAPConnection conn = new LDAPConnection(this.socketFactory, this.connectionOptions, address, port);
                RoundRobinServerSet.doBindPostConnectAndHealthCheckProcessing(conn, this.bindRequest, this.postConnectProcessor, healthCheck);
                this.associateConnectionWithThisServerSet(conn);
                return conn;
            } catch (LDAPException e) {
                Debug.debugException(e);
                lastException = e;
                if (this.blacklistManager == null) continue;
                this.blacklistManager.addToBlacklist(address, port, healthCheck);
                continue;
            }
        }
        for (i = 0; i < blacklistedAddresses.length; ++i) {
            int slotNumber = (int)((counterValue + (long)i) % (long)blacklistedAddresses.length);
            String address = blacklistedAddresses[slotNumber];
            int port = blacklistedPorts[slotNumber];
            try {
                LDAPConnection conn = new LDAPConnection(this.socketFactory, this.connectionOptions, address, port);
                RoundRobinServerSet.doBindPostConnectAndHealthCheckProcessing(conn, this.bindRequest, this.postConnectProcessor, healthCheck);
                this.associateConnectionWithThisServerSet(conn);
                this.blacklistManager.removeFromBlacklist(new ObjectPair<String, Integer>(conn.getConnectedAddress(), conn.getConnectedPort()));
                return conn;
            } catch (LDAPException e) {
                Debug.debugException(e);
                lastException = e;
                continue;
            }
        }
        throw lastException;
    }

    @Nullable
    public ServerSetBlacklistManager getBlacklistManager() {
        return this.blacklistManager;
    }

    @Override
    public void shutDown() {
        if (this.blacklistManager != null) {
            this.blacklistManager.shutDown();
        }
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("RoundRobinServerSet(servers={");
        for (int i = 0; i < this.addresses.length; ++i) {
            if (i > 0) {
                buffer.append(", ");
            }
            buffer.append(this.addresses[i]);
            buffer.append(':');
            buffer.append(this.ports[i]);
        }
        buffer.append("}, includesAuthentication=");
        buffer.append(this.bindRequest != null);
        buffer.append(", includesPostConnectProcessing=");
        buffer.append(this.postConnectProcessor != null);
        buffer.append(')');
    }
}

