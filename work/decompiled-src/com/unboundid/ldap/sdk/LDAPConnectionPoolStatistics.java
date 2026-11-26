/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.AbstractConnectionPool;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;
import java.util.concurrent.atomic.AtomicLong;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.MOSTLY_THREADSAFE)
public final class LDAPConnectionPoolStatistics
implements Serializable {
    private static final long serialVersionUID = 1493039391352814874L;
    @NotNull
    private final AtomicLong numConnectionsClosedDefunct;
    @NotNull
    private final AtomicLong numConnectionsClosedExpired;
    @NotNull
    private final AtomicLong numConnectionsClosedUnneeded;
    @NotNull
    private final AtomicLong numFailedCheckouts;
    @NotNull
    private final AtomicLong numFailedConnectionAttempts;
    @NotNull
    private final AtomicLong numReleasedValid;
    @NotNull
    private final AtomicLong numSuccessfulCheckouts;
    @NotNull
    private final AtomicLong numSuccessfulCheckoutsAfterWait;
    @NotNull
    private final AtomicLong numSuccessfulCheckoutsNewConnection;
    @NotNull
    private final AtomicLong numSuccessfulCheckoutsWithoutWait;
    @NotNull
    private final AtomicLong numSuccessfulConnectionAttempts;
    @NotNull
    private final AbstractConnectionPool pool;

    public LDAPConnectionPoolStatistics(@NotNull AbstractConnectionPool pool) {
        this.pool = pool;
        this.numSuccessfulConnectionAttempts = new AtomicLong(0L);
        this.numFailedConnectionAttempts = new AtomicLong(0L);
        this.numConnectionsClosedDefunct = new AtomicLong(0L);
        this.numConnectionsClosedExpired = new AtomicLong(0L);
        this.numConnectionsClosedUnneeded = new AtomicLong(0L);
        this.numSuccessfulCheckouts = new AtomicLong(0L);
        this.numSuccessfulCheckoutsAfterWait = new AtomicLong(0L);
        this.numSuccessfulCheckoutsNewConnection = new AtomicLong(0L);
        this.numSuccessfulCheckoutsWithoutWait = new AtomicLong(0L);
        this.numFailedCheckouts = new AtomicLong(0L);
        this.numReleasedValid = new AtomicLong(0L);
    }

    public void reset() {
        this.numSuccessfulConnectionAttempts.set(0L);
        this.numFailedConnectionAttempts.set(0L);
        this.numConnectionsClosedDefunct.set(0L);
        this.numConnectionsClosedExpired.set(0L);
        this.numConnectionsClosedUnneeded.set(0L);
        this.numSuccessfulCheckouts.set(0L);
        this.numSuccessfulCheckoutsAfterWait.set(0L);
        this.numSuccessfulCheckoutsNewConnection.set(0L);
        this.numSuccessfulCheckoutsWithoutWait.set(0L);
        this.numFailedCheckouts.set(0L);
        this.numReleasedValid.set(0L);
    }

    public long getNumSuccessfulConnectionAttempts() {
        return this.numSuccessfulConnectionAttempts.get();
    }

    void incrementNumSuccessfulConnectionAttempts() {
        this.numSuccessfulConnectionAttempts.incrementAndGet();
    }

    public long getNumFailedConnectionAttempts() {
        return this.numFailedConnectionAttempts.get();
    }

    void incrementNumFailedConnectionAttempts() {
        this.numFailedConnectionAttempts.incrementAndGet();
    }

    public long getNumConnectionsClosedDefunct() {
        return this.numConnectionsClosedDefunct.get();
    }

    void incrementNumConnectionsClosedDefunct() {
        this.numConnectionsClosedDefunct.incrementAndGet();
    }

    public long getNumConnectionsClosedExpired() {
        return this.numConnectionsClosedExpired.get();
    }

    void incrementNumConnectionsClosedExpired() {
        this.numConnectionsClosedExpired.incrementAndGet();
    }

    public long getNumConnectionsClosedUnneeded() {
        return this.numConnectionsClosedUnneeded.get();
    }

    void incrementNumConnectionsClosedUnneeded() {
        this.numConnectionsClosedUnneeded.incrementAndGet();
    }

    public long getNumSuccessfulCheckouts() {
        return this.numSuccessfulCheckouts.get();
    }

    public long getNumSuccessfulCheckoutsWithoutWaiting() {
        return this.numSuccessfulCheckoutsWithoutWait.get();
    }

    public long getNumSuccessfulCheckoutsAfterWaiting() {
        return this.numSuccessfulCheckoutsAfterWait.get();
    }

    public long getNumSuccessfulCheckoutsNewConnection() {
        return this.numSuccessfulCheckoutsNewConnection.get();
    }

    void incrementNumSuccessfulCheckoutsWithoutWaiting() {
        this.numSuccessfulCheckouts.incrementAndGet();
        this.numSuccessfulCheckoutsWithoutWait.incrementAndGet();
    }

    void incrementNumSuccessfulCheckoutsAfterWaiting() {
        this.numSuccessfulCheckouts.incrementAndGet();
        this.numSuccessfulCheckoutsAfterWait.incrementAndGet();
    }

    void incrementNumSuccessfulCheckoutsNewConnection() {
        this.numSuccessfulCheckouts.incrementAndGet();
        this.numSuccessfulCheckoutsNewConnection.incrementAndGet();
    }

    public long getNumFailedCheckouts() {
        return this.numFailedCheckouts.get();
    }

    void incrementNumFailedCheckouts() {
        this.numFailedCheckouts.incrementAndGet();
    }

    public long getNumReleasedValid() {
        return this.numReleasedValid.get();
    }

    void incrementNumReleasedValid() {
        this.numReleasedValid.incrementAndGet();
    }

    public int getNumAvailableConnections() {
        return this.pool.getCurrentAvailableConnections();
    }

    public int getMaximumAvailableConnections() {
        return this.pool.getMaximumAvailableConnections();
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        long availableConns = this.pool.getCurrentAvailableConnections();
        long maxConns = this.pool.getMaximumAvailableConnections();
        long successfulConns = this.numSuccessfulConnectionAttempts.get();
        long failedConns = this.numFailedConnectionAttempts.get();
        long connsClosedDefunct = this.numConnectionsClosedDefunct.get();
        long connsClosedExpired = this.numConnectionsClosedExpired.get();
        long connsClosedUnneeded = this.numConnectionsClosedUnneeded.get();
        long successfulCheckouts = this.numSuccessfulCheckouts.get();
        long failedCheckouts = this.numFailedCheckouts.get();
        long releasedValid = this.numReleasedValid.get();
        buffer.append("LDAPConnectionPoolStatistics(numAvailableConnections=");
        buffer.append(availableConns);
        buffer.append(", maxAvailableConnections=");
        buffer.append(maxConns);
        buffer.append(", numSuccessfulConnectionAttempts=");
        buffer.append(successfulConns);
        buffer.append(", numFailedConnectionAttempts=");
        buffer.append(failedConns);
        buffer.append(", numConnectionsClosedDefunct=");
        buffer.append(connsClosedDefunct);
        buffer.append(", numConnectionsClosedExpired=");
        buffer.append(connsClosedExpired);
        buffer.append(", numConnectionsClosedUnneeded=");
        buffer.append(connsClosedUnneeded);
        buffer.append(", numSuccessfulCheckouts=");
        buffer.append(successfulCheckouts);
        buffer.append(", numFailedCheckouts=");
        buffer.append(failedCheckouts);
        buffer.append(", numReleasedValid=");
        buffer.append(releasedValid);
        buffer.append(')');
    }
}

