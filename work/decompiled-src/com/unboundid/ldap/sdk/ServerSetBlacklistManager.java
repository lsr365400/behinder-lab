/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.BindRequest;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPConnectionOptions;
import com.unboundid.ldap.sdk.LDAPConnectionPoolHealthCheck;
import com.unboundid.ldap.sdk.PostConnectProcessor;
import com.unboundid.ldap.sdk.ServerSet;
import com.unboundid.ldap.sdk.ServerSetBlacklistManagerTimerTask;
import com.unboundid.util.Debug;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ObjectPair;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import javax.net.SocketFactory;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ServerSetBlacklistManager {
    @NotNull
    private final AtomicReference<Timer> timerReference;
    @Nullable
    private final BindRequest bindRequest;
    @NotNull
    private final LDAPConnectionOptions connectionOptions;
    private final long checkIntervalMillis;
    @NotNull
    private final Map<ObjectPair<String, Integer>, LDAPConnectionPoolHealthCheck> blacklistedServers;
    @Nullable
    private final PostConnectProcessor postConnectProcessor;
    @NotNull
    private final SocketFactory socketFactory;
    @NotNull
    private final String serverSetString;

    ServerSetBlacklistManager(@NotNull ServerSet serverSet, @Nullable SocketFactory socketFactory, @Nullable LDAPConnectionOptions connectionOptions, @Nullable BindRequest bindRequest, @Nullable PostConnectProcessor postConnectProcessor, long checkIntervalMillis) {
        Validator.ensureTrue(checkIntervalMillis > 0L, "ServerSetBlacklistManager.checkIntervalMillis must be greater than zero.");
        this.checkIntervalMillis = checkIntervalMillis;
        this.serverSetString = serverSet.toString();
        this.socketFactory = socketFactory == null ? SocketFactory.getDefault() : socketFactory;
        this.connectionOptions = connectionOptions == null ? new LDAPConnectionOptions() : connectionOptions;
        this.bindRequest = bindRequest;
        this.postConnectProcessor = postConnectProcessor;
        this.blacklistedServers = new ConcurrentHashMap<ObjectPair<String, Integer>, LDAPConnectionPoolHealthCheck>(StaticUtils.computeMapCapacity(10));
        this.timerReference = new AtomicReference();
    }

    public boolean isEmpty() {
        if (this.blacklistedServers.isEmpty()) {
            return true;
        }
        this.ensureTimerIsRunning();
        return false;
    }

    public int size() {
        if (this.blacklistedServers.isEmpty()) {
            return 0;
        }
        this.ensureTimerIsRunning();
        return this.blacklistedServers.size();
    }

    @NotNull
    public Set<ObjectPair<String, Integer>> getBlacklistedServers() {
        if (!this.blacklistedServers.isEmpty()) {
            this.ensureTimerIsRunning();
        }
        return Collections.unmodifiableSet(new HashSet<ObjectPair<String, Integer>>(this.blacklistedServers.keySet()));
    }

    public boolean isBlacklisted(@NotNull String host, int port) {
        if (this.blacklistedServers.isEmpty()) {
            return false;
        }
        this.ensureTimerIsRunning();
        return this.blacklistedServers.containsKey(new ObjectPair<String, Integer>(host, port));
    }

    public boolean isBlacklisted(@NotNull ObjectPair<String, Integer> hostPort) {
        if (this.blacklistedServers.isEmpty()) {
            return false;
        }
        this.ensureTimerIsRunning();
        return this.blacklistedServers.containsKey(hostPort);
    }

    void addToBlacklist(@NotNull String host, int port, @Nullable LDAPConnectionPoolHealthCheck healthCheck) {
        this.addToBlacklist(new ObjectPair<String, Integer>(host, port), healthCheck);
    }

    void addToBlacklist(@NotNull ObjectPair<String, Integer> hostPort, @Nullable LDAPConnectionPoolHealthCheck healthCheck) {
        if (healthCheck == null) {
            this.blacklistedServers.put(hostPort, new LDAPConnectionPoolHealthCheck());
        } else {
            this.blacklistedServers.put(hostPort, healthCheck);
        }
        this.ensureTimerIsRunning();
    }

    void removeFromBlacklist(@NotNull String host, int port) {
        this.removeFromBlacklist(new ObjectPair<String, Integer>(host, port));
    }

    void removeFromBlacklist(@NotNull ObjectPair<String, Integer> hostPort) {
        this.blacklistedServers.remove(hostPort);
        if (!this.blacklistedServers.isEmpty()) {
            this.ensureTimerIsRunning();
        }
    }

    void clear() {
        this.blacklistedServers.clear();
    }

    private synchronized void ensureTimerIsRunning() {
        Timer timer = this.timerReference.get();
        if (timer == null) {
            timer = new Timer("ServerSet Blacklist Manager Timer for " + this.serverSetString, true);
            this.timerReference.set(timer);
            timer.scheduleAtFixedRate((TimerTask)new ServerSetBlacklistManagerTimerTask(this), this.checkIntervalMillis, this.checkIntervalMillis);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void checkBlacklistedServers() {
        Iterator<Map.Entry<ObjectPair<String, Integer>, LDAPConnectionPoolHealthCheck>> iterator2 = this.blacklistedServers.entrySet().iterator();
        while (iterator2.hasNext()) {
            Map.Entry<ObjectPair<String, Integer>, LDAPConnectionPoolHealthCheck> e = iterator2.next();
            ObjectPair<String, Integer> hostPort = e.getKey();
            LDAPConnectionPoolHealthCheck healthCheck = e.getValue();
            try {
                LDAPConnection conn = new LDAPConnection(this.socketFactory, this.connectionOptions, hostPort.getFirst(), hostPort.getSecond());
                Throwable throwable = null;
                try {
                    ServerSet.doBindPostConnectAndHealthCheckProcessing(conn, this.bindRequest, this.postConnectProcessor, healthCheck);
                    iterator2.remove();
                } catch (Throwable throwable2) {
                    throwable = throwable2;
                    throw throwable2;
                } finally {
                    if (conn == null) continue;
                    if (throwable != null) {
                        try {
                            conn.close();
                        } catch (Throwable x2) {
                            throwable.addSuppressed(x2);
                        }
                        continue;
                    }
                    conn.close();
                }
            } catch (Exception ex) {
                Debug.debugException(ex);
            }
        }
        if (this.blacklistedServers.isEmpty()) {
            ServerSetBlacklistManager serverSetBlacklistManager = this;
            synchronized (serverSetBlacklistManager) {
                if (this.blacklistedServers.isEmpty()) {
                    Timer timer = this.timerReference.getAndSet(null);
                    if (timer != null) {
                        timer.cancel();
                        timer.purge();
                    }
                    return;
                }
            }
        }
    }

    public synchronized void shutDown() {
        Timer timer = this.timerReference.getAndSet(null);
        if (timer != null) {
            timer.cancel();
            timer.purge();
        }
        this.blacklistedServers.clear();
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("ServerSetBlacklistManager(serverSet='");
        buffer.append(this.serverSetString);
        buffer.append("', blacklistedServers={");
        Iterator<ObjectPair<String, Integer>> iterator2 = this.blacklistedServers.keySet().iterator();
        while (iterator2.hasNext()) {
            ObjectPair<String, Integer> hostPort = iterator2.next();
            buffer.append('\'');
            buffer.append(hostPort.getFirst());
            buffer.append(':');
            buffer.append(hostPort.getSecond());
            buffer.append('\'');
            if (!iterator2.hasNext()) continue;
            buffer.append(',');
        }
        buffer.append("}, checkIntervalMillis=");
        buffer.append(this.checkIntervalMillis);
        buffer.append(')');
    }
}

