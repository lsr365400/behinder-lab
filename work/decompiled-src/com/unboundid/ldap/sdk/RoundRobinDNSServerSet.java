/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.BindRequest;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPConnectionOptions;
import com.unboundid.ldap.sdk.LDAPConnectionPoolHealthCheck;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPMessages;
import com.unboundid.ldap.sdk.PostConnectProcessor;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.ServerSet;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ObjectPair;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadLocalRandom;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import javax.naming.NamingEnumeration;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.InitialDirContext;
import javax.net.SocketFactory;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class RoundRobinDNSServerSet
extends ServerSet {
    @NotNull
    static final String PROPERTY_DEFAULT_ADDRESSES = RoundRobinDNSServerSet.class.getName() + ".defaultAddresses";
    @NotNull
    private final AddressSelectionMode selectionMode;
    @NotNull
    private final AtomicLong roundRobinCounter;
    @NotNull
    private final AtomicReference<ObjectPair<InetAddress[], Long>> resolvedAddressesWithTimeout;
    @Nullable
    private final BindRequest bindRequest;
    @Nullable
    private final Hashtable<String, String> jndiProperties;
    private final int port;
    @NotNull
    private final LDAPConnectionOptions connectionOptions;
    private final long cacheTimeoutMillis;
    @Nullable
    private final PostConnectProcessor postConnectProcessor;
    @NotNull
    private final SocketFactory socketFactory;
    @NotNull
    private final String hostname;
    @Nullable
    private final String providerURL;
    @NotNull
    private final String[] dnsRecordTypes;

    public RoundRobinDNSServerSet(@NotNull String hostname, int port, @NotNull AddressSelectionMode selectionMode, long cacheTimeoutMillis, @Nullable String providerURL, @Nullable SocketFactory socketFactory, @Nullable LDAPConnectionOptions connectionOptions) {
        this(hostname, port, selectionMode, cacheTimeoutMillis, providerURL, null, null, socketFactory, connectionOptions);
    }

    public RoundRobinDNSServerSet(@NotNull String hostname, int port, @NotNull AddressSelectionMode selectionMode, long cacheTimeoutMillis, @Nullable String providerURL, @Nullable Properties jndiProperties, @Nullable String[] dnsRecordTypes, @Nullable SocketFactory socketFactory, @Nullable LDAPConnectionOptions connectionOptions) {
        this(hostname, port, selectionMode, cacheTimeoutMillis, providerURL, jndiProperties, dnsRecordTypes, socketFactory, connectionOptions, null, null);
    }

    public RoundRobinDNSServerSet(@NotNull String hostname, int port, @NotNull AddressSelectionMode selectionMode, long cacheTimeoutMillis, @Nullable String providerURL, @Nullable Properties jndiProperties, @Nullable String[] dnsRecordTypes, @Nullable SocketFactory socketFactory, @Nullable LDAPConnectionOptions connectionOptions, @Nullable BindRequest bindRequest, @Nullable PostConnectProcessor postConnectProcessor) {
        Validator.ensureNotNull(hostname);
        Validator.ensureTrue(port >= 1 && port <= 65535);
        Validator.ensureNotNull((Object)selectionMode);
        this.hostname = hostname;
        this.port = port;
        this.selectionMode = selectionMode;
        this.providerURL = providerURL;
        this.bindRequest = bindRequest;
        this.postConnectProcessor = postConnectProcessor;
        if (jndiProperties == null) {
            if (providerURL == null) {
                this.jndiProperties = null;
            } else {
                this.jndiProperties = new Hashtable(2);
                this.jndiProperties.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
                this.jndiProperties.put("java.naming.provider.url", providerURL);
            }
        } else {
            this.jndiProperties = new Hashtable(jndiProperties.size() + 2);
            for (Map.Entry e : jndiProperties.entrySet()) {
                this.jndiProperties.put(String.valueOf(e.getKey()), String.valueOf(e.getValue()));
            }
            if (!this.jndiProperties.containsKey("java.naming.factory.initial")) {
                this.jndiProperties.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
            }
            if (!this.jndiProperties.containsKey("java.naming.provider.url") && providerURL != null) {
                this.jndiProperties.put("java.naming.provider.url", providerURL);
            }
        }
        this.dnsRecordTypes = dnsRecordTypes == null ? new String[]{"A"} : dnsRecordTypes;
        this.cacheTimeoutMillis = cacheTimeoutMillis > 0L ? cacheTimeoutMillis : 0L;
        this.socketFactory = socketFactory == null ? SocketFactory.getDefault() : socketFactory;
        this.connectionOptions = connectionOptions == null ? new LDAPConnectionOptions() : connectionOptions;
        this.roundRobinCounter = new AtomicLong(0L);
        this.resolvedAddressesWithTimeout = new AtomicReference();
    }

    @NotNull
    public String getHostname() {
        return this.hostname;
    }

    public int getPort() {
        return this.port;
    }

    @NotNull
    public AddressSelectionMode getAddressSelectionMode() {
        return this.selectionMode;
    }

    public long getCacheTimeoutMillis() {
        return this.cacheTimeoutMillis;
    }

    @Nullable
    public String getProviderURL() {
        return this.providerURL;
    }

    @Nullable
    public Map<String, String> getJNDIProperties() {
        if (this.jndiProperties == null) {
            return null;
        }
        return Collections.unmodifiableMap(this.jndiProperties);
    }

    @NotNull
    public String[] getDNSRecordTypes() {
        return this.dnsRecordTypes;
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

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    public synchronized LDAPConnection getConnection(@Nullable LDAPConnectionPoolHealthCheck healthCheck) throws LDAPException {
        LDAPException firstException = null;
        LDAPConnection conn = new LDAPConnection(this.socketFactory, this.connectionOptions);
        for (InetAddress a : this.orderAddresses(this.resolveHostname())) {
            boolean close = true;
            try {
                conn.connect(this.hostname, a, this.port, this.connectionOptions.getConnectTimeoutMillis());
                RoundRobinDNSServerSet.doBindPostConnectAndHealthCheckProcessing(conn, this.bindRequest, this.postConnectProcessor, healthCheck);
                close = false;
                this.associateConnectionWithThisServerSet(conn);
                LDAPConnection lDAPConnection = conn;
                return lDAPConnection;
            } catch (LDAPException le) {
                Debug.debugException(le);
                if (firstException != null) continue;
                firstException = le;
            } finally {
                if (!close) continue;
                conn.close();
            }
        }
        throw firstException;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @NotNull
    InetAddress[] resolveHostname() throws LDAPException {
        InetAddress[] addresses;
        ObjectPair<InetAddress[], Long> pair;
        block13: {
            pair = this.resolvedAddressesWithTimeout.get();
            if (pair != null && pair.getSecond() >= System.currentTimeMillis()) {
                return pair.getFirst();
            }
            addresses = null;
            try {
                Attributes attributes;
                if (this.jndiProperties == null) {
                    addresses = this.connectionOptions.getNameResolver().getAllByName(this.hostname);
                    break block13;
                }
                try (InitialDirContext context = new InitialDirContext(this.jndiProperties);){
                    attributes = context.getAttributes(this.hostname, this.dnsRecordTypes);
                }
                if (attributes != null) {
                    ArrayList<InetAddress> addressList = new ArrayList<InetAddress>(10);
                    for (String recordType : this.dnsRecordTypes) {
                        Attribute a = attributes.get(recordType);
                        if (a == null) continue;
                        NamingEnumeration<?> values2 = a.getAll();
                        while (values2.hasMore()) {
                            Object value = values2.next();
                            addressList.add(this.getInetAddressForIP(String.valueOf(value)));
                        }
                    }
                    if (!addressList.isEmpty()) {
                        addresses = new InetAddress[addressList.size()];
                        addressList.toArray(addresses);
                    }
                }
            } catch (Exception e) {
                Debug.debugException(e);
                addresses = this.getDefaultAddresses();
            }
        }
        if (addresses != null && addresses.length > 0) {
            long timeoutTime = this.cacheTimeoutMillis > 0L ? System.currentTimeMillis() + this.cacheTimeoutMillis : System.currentTimeMillis() - 1L;
            this.resolvedAddressesWithTimeout.set(new ObjectPair<InetAddress[], Long>(addresses, timeoutTime));
            return addresses;
        }
        if (pair != null) {
            return pair.getFirst();
        }
        throw new LDAPException(ResultCode.CONNECT_ERROR, LDAPMessages.ERR_ROUND_ROBIN_DNS_SERVER_SET_CANNOT_RESOLVE.get(this.hostname));
    }

    @NotNull
    List<InetAddress> orderAddresses(@NotNull InetAddress[] addresses) {
        ArrayList<InetAddress> l = new ArrayList<InetAddress>(addresses.length);
        switch (this.selectionMode) {
            case RANDOM: {
                l.addAll(Arrays.asList(addresses));
                Collections.shuffle(l, ThreadLocalRandom.get());
                break;
            }
            case ROUND_ROBIN: {
                int index;
                int i;
                for (i = index = (int)(this.roundRobinCounter.getAndIncrement() % (long)addresses.length); i < addresses.length; ++i) {
                    l.add(addresses[i]);
                }
                for (i = 0; i < index; ++i) {
                    l.add(addresses[i]);
                }
                break;
            }
            default: {
                l.addAll(Arrays.asList(addresses));
            }
        }
        return l;
    }

    @NotNull
    InetAddress[] getDefaultAddresses() {
        String defaultAddrsStr = StaticUtils.getSystemProperty(PROPERTY_DEFAULT_ADDRESSES);
        if (defaultAddrsStr == null) {
            return null;
        }
        StringTokenizer tokenizer = new StringTokenizer(defaultAddrsStr, " ,");
        InetAddress[] addresses = new InetAddress[tokenizer.countTokens()];
        for (int i = 0; i < addresses.length; ++i) {
            try {
                addresses[i] = this.getInetAddressForIP(tokenizer.nextToken());
                continue;
            } catch (Exception e) {
                Debug.debugException(e);
                return null;
            }
        }
        return addresses;
    }

    @NotNull
    private InetAddress getInetAddressForIP(@NotNull String ipAddress) throws UnknownHostException {
        InetAddress byName = this.connectionOptions.getNameResolver().getByName(String.valueOf(ipAddress));
        return InetAddress.getByAddress(this.hostname, byName.getAddress());
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("RoundRobinDNSServerSet(hostname='");
        buffer.append(this.hostname);
        buffer.append("', port=");
        buffer.append(this.port);
        buffer.append(", addressSelectionMode=");
        buffer.append(this.selectionMode.name());
        buffer.append(", cacheTimeoutMillis=");
        buffer.append(this.cacheTimeoutMillis);
        if (this.providerURL != null) {
            buffer.append(", providerURL='");
            buffer.append(this.providerURL);
            buffer.append('\'');
        }
        buffer.append(", includesAuthentication=");
        buffer.append(this.bindRequest != null);
        buffer.append(", includesPostConnectProcessing=");
        buffer.append(this.postConnectProcessor != null);
        buffer.append(')');
    }

    public static enum AddressSelectionMode {
        FAILOVER,
        RANDOM,
        ROUND_ROBIN;


        @Nullable
        public static AddressSelectionMode forName(@NotNull String name) {
            switch (StaticUtils.toLowerCase(name)) {
                case "failover": {
                    return FAILOVER;
                }
                case "random": {
                    return RANDOM;
                }
                case "roundrobin": 
                case "round-robin": 
                case "round_robin": {
                    return ROUND_ROBIN;
                }
            }
            return null;
        }
    }
}

