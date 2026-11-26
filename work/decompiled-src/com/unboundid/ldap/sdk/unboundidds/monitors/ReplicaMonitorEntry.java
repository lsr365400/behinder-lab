/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.monitors;

import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.unboundidds.monitors.MonitorAttribute;
import com.unboundid.ldap.sdk.unboundidds.monitors.MonitorEntry;
import com.unboundid.ldap.sdk.unboundidds.monitors.MonitorMessages;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ReplicaMonitorEntry
extends MonitorEntry {
    @NotNull
    static final String REPLICA_MONITOR_OC = "ds-replica-monitor-entry";
    @NotNull
    private static final String ATTR_BASE_DN = "base-dn";
    @NotNull
    private static final String ATTR_CONNECTED_TO = "connected-to";
    @NotNull
    private static final String ATTR_CURRENT_RECEIVE_WINDOW_SIZE = "current-rcv-window";
    @NotNull
    private static final String ATTR_CURRENT_SEND_WINDOW_SIZE = "current-send-window";
    @NotNull
    private static final String ATTR_GENERATION_ID = "generation-id";
    @NotNull
    private static final String ATTR_LOST_CONNECTIONS = "lost-connections";
    @NotNull
    private static final String ATTR_MAX_RECEIVE_WINDOW_SIZE = "max-rcv-window";
    @NotNull
    private static final String ATTR_MAX_SEND_WINDOW_SIZE = "max-send-window";
    @NotNull
    private static final String ATTR_PENDING_UPDATES = "pending-updates";
    @NotNull
    private static final String ATTR_RECEIVED_UPDATES = "received-updates";
    @NotNull
    private static final String ATTR_REPLICA_ID = "replica-id";
    @NotNull
    private static final String ATTR_RESOLVED_MODIFY_CONFLICTS = "resolved-modify-conflicts";
    @NotNull
    private static final String ATTR_RESOLVED_NAMING_CONFLICTS = "resolved-naming-conflicts";
    @NotNull
    private static final String ATTR_SENT_UPDATES = "sent-updates";
    @NotNull
    private static final String ATTR_SSL_ENCRYPTION = "ssl-encryption";
    @NotNull
    private static final String ATTR_SUCCESSFUL_REPLAYED = "replayed-updates-ok";
    @NotNull
    private static final String ATTR_TOTAL_REPLAYED = "replayed-updates";
    @NotNull
    private static final String ATTR_UNRESOLVED_NAMING_CONFLICTS = "unresolved-naming-conflicts";
    private static final long serialVersionUID = -9164207693317460579L;
    @Nullable
    private final Boolean useSSL = this.getBoolean("ssl-encryption");
    @Nullable
    private final Long currentReceiveWindowSize;
    @Nullable
    private final Long currentSendWindowSize;
    @Nullable
    private final Long lostConnections = this.getLong("lost-connections");
    @Nullable
    private final Long maxReceiveWindowSize;
    @Nullable
    private final Long maxSendWindowSize;
    @Nullable
    private final Long pendingUpdates;
    @Nullable
    private final Long receivedUpdates = this.getLong("received-updates");
    @Nullable
    private final Long replayedAfterModifyConflict;
    @Nullable
    private final Long replayedAfterNamingConflict;
    @Nullable
    private final Long replicationServerPort;
    @Nullable
    private final Long sentUpdates = this.getLong("sent-updates");
    @Nullable
    private final Long successfullyReplayed;
    @Nullable
    private final Long totalReplayed;
    @Nullable
    private final Long unresolvedNamingConflicts;
    @Nullable
    private final String baseDN;
    @Nullable
    private final String generationID;
    @Nullable
    private final String replicaID;
    @Nullable
    private final String replicationServerAddress;

    public ReplicaMonitorEntry(@NotNull Entry entry) {
        super(entry);
        this.pendingUpdates = this.getLong(ATTR_PENDING_UPDATES);
        this.totalReplayed = this.getLong(ATTR_TOTAL_REPLAYED);
        this.successfullyReplayed = this.getLong(ATTR_SUCCESSFUL_REPLAYED);
        this.replayedAfterModifyConflict = this.getLong(ATTR_RESOLVED_MODIFY_CONFLICTS);
        this.replayedAfterNamingConflict = this.getLong(ATTR_RESOLVED_NAMING_CONFLICTS);
        this.unresolvedNamingConflicts = this.getLong(ATTR_UNRESOLVED_NAMING_CONFLICTS);
        this.currentReceiveWindowSize = this.getLong(ATTR_CURRENT_RECEIVE_WINDOW_SIZE);
        this.currentSendWindowSize = this.getLong(ATTR_CURRENT_SEND_WINDOW_SIZE);
        this.maxReceiveWindowSize = this.getLong(ATTR_MAX_RECEIVE_WINDOW_SIZE);
        this.maxSendWindowSize = this.getLong(ATTR_MAX_SEND_WINDOW_SIZE);
        this.baseDN = this.getString(ATTR_BASE_DN);
        this.generationID = this.getString(ATTR_GENERATION_ID);
        this.replicaID = this.getString(ATTR_REPLICA_ID);
        String addr = null;
        Long port = null;
        String connectedTo = this.getString(ATTR_CONNECTED_TO);
        if (connectedTo != null) {
            try {
                int colonPos = connectedTo.indexOf(58);
                if (colonPos > 0) {
                    addr = connectedTo.substring(0, colonPos);
                    port = Long.parseLong(connectedTo.substring(colonPos + 1));
                }
            } catch (Exception e) {
                Debug.debugException(e);
                addr = null;
                port = null;
            }
        }
        this.replicationServerAddress = addr;
        this.replicationServerPort = port;
    }

    @Nullable
    public String getBaseDN() {
        return this.baseDN;
    }

    @Nullable
    public String getReplicaID() {
        return this.replicaID;
    }

    @Nullable
    public String getGenerationID() {
        return this.generationID;
    }

    @Nullable
    public String getReplicationServerAddress() {
        return this.replicationServerAddress;
    }

    @Nullable
    public Long getReplicationServerPort() {
        return this.replicationServerPort;
    }

    @Nullable
    public Boolean useSSL() {
        return this.useSSL;
    }

    @Nullable
    public Long getLostConnections() {
        return this.lostConnections;
    }

    @Nullable
    public Long getReceivedUpdates() {
        return this.receivedUpdates;
    }

    @Nullable
    public Long getSentUpdates() {
        return this.sentUpdates;
    }

    @Nullable
    public Long getPendingUpdates() {
        return this.pendingUpdates;
    }

    @Nullable
    public Long getTotalUpdatesReplayed() {
        return this.totalReplayed;
    }

    @Nullable
    public Long getUpdatesSuccessfullyReplayed() {
        return this.successfullyReplayed;
    }

    @Nullable
    public Long getUpdatesReplayedAfterModifyConflict() {
        return this.replayedAfterModifyConflict;
    }

    @Nullable
    public Long getUpdatesReplayedAfterNamingConflict() {
        return this.replayedAfterNamingConflict;
    }

    @Nullable
    public Long getUnresolvedNamingConflicts() {
        return this.unresolvedNamingConflicts;
    }

    @Nullable
    public Long getCurrentReceiveWindowSize() {
        return this.currentReceiveWindowSize;
    }

    @Nullable
    public Long getCurrentSendWindowSize() {
        return this.currentSendWindowSize;
    }

    @Nullable
    public Long getMaximumReceiveWindowSize() {
        return this.maxReceiveWindowSize;
    }

    @Nullable
    public Long getMaximumSendWindowSize() {
        return this.maxSendWindowSize;
    }

    @Override
    @NotNull
    public String getMonitorDisplayName() {
        return MonitorMessages.INFO_REPLICA_MONITOR_DISPNAME.get();
    }

    @Override
    @NotNull
    public String getMonitorDescription() {
        return MonitorMessages.INFO_REPLICA_MONITOR_DESC.get();
    }

    @Override
    @NotNull
    public Map<String, MonitorAttribute> getMonitorAttributes() {
        LinkedHashMap<String, MonitorAttribute> attrs = new LinkedHashMap<String, MonitorAttribute>(StaticUtils.computeMapCapacity(30));
        if (this.baseDN != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_BASE_DN, MonitorMessages.INFO_REPLICA_DISPNAME_BASE_DN.get(), MonitorMessages.INFO_REPLICA_DESC_BASE_DN.get(), this.baseDN);
        }
        if (this.replicaID != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_REPLICA_ID, MonitorMessages.INFO_REPLICA_DISPNAME_REPLICA_ID.get(), MonitorMessages.INFO_REPLICA_DESC_REPLICA_ID.get(), this.replicaID);
        }
        if (this.generationID != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_GENERATION_ID, MonitorMessages.INFO_REPLICA_DISPNAME_GENERATION_ID.get(), MonitorMessages.INFO_REPLICA_DESC_GENERATION_ID.get(), this.generationID);
        }
        if (this.replicationServerAddress != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_CONNECTED_TO, MonitorMessages.INFO_REPLICA_DISPNAME_CONNECTED_TO.get(), MonitorMessages.INFO_REPLICA_DESC_CONNECTED_TO.get(), this.replicationServerAddress + ':' + this.replicationServerPort);
        }
        if (this.useSSL != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_SSL_ENCRYPTION, MonitorMessages.INFO_REPLICA_DISPNAME_USE_SSL.get(), MonitorMessages.INFO_REPLICA_DESC_USE_SSL.get(), this.useSSL);
        }
        if (this.lostConnections != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_LOST_CONNECTIONS, MonitorMessages.INFO_REPLICA_DISPNAME_LOST_CONNECTIONS.get(), MonitorMessages.INFO_REPLICA_DESC_LOST_CONNECTIONS.get(), this.lostConnections);
        }
        if (this.receivedUpdates != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_RECEIVED_UPDATES, MonitorMessages.INFO_REPLICA_DISPNAME_RECEIVED_UPDATES.get(), MonitorMessages.INFO_REPLICA_DESC_RECEIVED_UPDATES.get(), this.receivedUpdates);
        }
        if (this.sentUpdates != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_SENT_UPDATES, MonitorMessages.INFO_REPLICA_DISPNAME_SENT_UPDATES.get(), MonitorMessages.INFO_REPLICA_DESC_SENT_UPDATES.get(), this.sentUpdates);
        }
        if (this.pendingUpdates != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_PENDING_UPDATES, MonitorMessages.INFO_REPLICA_DISPNAME_PENDING_UPDATES.get(), MonitorMessages.INFO_REPLICA_DESC_PENDING_UPDATES.get(), this.pendingUpdates);
        }
        if (this.totalReplayed != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_TOTAL_REPLAYED, MonitorMessages.INFO_REPLICA_DISPNAME_TOTAL_REPLAYED.get(), MonitorMessages.INFO_REPLICA_DESC_TOTAL_REPLAYED.get(), this.totalReplayed);
        }
        if (this.successfullyReplayed != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_SUCCESSFUL_REPLAYED, MonitorMessages.INFO_REPLICA_DISPNAME_SUCCESSFUL_REPLAYED.get(), MonitorMessages.INFO_REPLICA_DESC_SUCCESSFUL_REPLAYED.get(), this.successfullyReplayed);
        }
        if (this.replayedAfterModifyConflict != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_RESOLVED_MODIFY_CONFLICTS, MonitorMessages.INFO_REPLICA_DISPNAME_RESOLVED_MODIFY_CONFLICTS.get(), MonitorMessages.INFO_REPLICA_DESC_RESOLVED_MODIFY_CONFLICTS.get(), this.replayedAfterModifyConflict);
        }
        if (this.replayedAfterNamingConflict != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_RESOLVED_NAMING_CONFLICTS, MonitorMessages.INFO_REPLICA_DISPNAME_RESOLVED_NAMING_CONFLICTS.get(), MonitorMessages.INFO_REPLICA_DESC_RESOLVED_NAMING_CONFLICTS.get(), this.replayedAfterNamingConflict);
        }
        if (this.unresolvedNamingConflicts != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_UNRESOLVED_NAMING_CONFLICTS, MonitorMessages.INFO_REPLICA_DISPNAME_UNRESOLVED_NAMING_CONFLICTS.get(), MonitorMessages.INFO_REPLICA_DESC_UNRESOLVED_NAMING_CONFLICTS.get(), this.unresolvedNamingConflicts);
        }
        if (this.currentReceiveWindowSize != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_CURRENT_RECEIVE_WINDOW_SIZE, MonitorMessages.INFO_REPLICA_DISPNAME_CURRENT_RECEIVE_WINDOW_SIZE.get(), MonitorMessages.INFO_REPLICA_DESC_CURRENT_RECEIVE_WINDOW_SIZE.get(), this.currentReceiveWindowSize);
        }
        if (this.currentSendWindowSize != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_CURRENT_SEND_WINDOW_SIZE, MonitorMessages.INFO_REPLICA_DISPNAME_CURRENT_SEND_WINDOW_SIZE.get(), MonitorMessages.INFO_REPLICA_DESC_CURRENT_SEND_WINDOW_SIZE.get(), this.currentSendWindowSize);
        }
        if (this.maxReceiveWindowSize != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_MAX_RECEIVE_WINDOW_SIZE, MonitorMessages.INFO_REPLICA_DISPNAME_MAX_RECEIVE_WINDOW_SIZE.get(), MonitorMessages.INFO_REPLICA_DESC_MAX_RECEIVE_WINDOW_SIZE.get(), this.maxReceiveWindowSize);
        }
        if (this.maxSendWindowSize != null) {
            ReplicaMonitorEntry.addMonitorAttribute(attrs, ATTR_MAX_SEND_WINDOW_SIZE, MonitorMessages.INFO_REPLICA_DISPNAME_MAX_SEND_WINDOW_SIZE.get(), MonitorMessages.INFO_REPLICA_DESC_MAX_SEND_WINDOW_SIZE.get(), this.maxSendWindowSize);
        }
        return Collections.unmodifiableMap(attrs);
    }
}

