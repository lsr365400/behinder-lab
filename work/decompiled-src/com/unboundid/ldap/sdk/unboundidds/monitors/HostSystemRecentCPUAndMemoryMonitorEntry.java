/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.monitors;

import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.unboundidds.monitors.MonitorAttribute;
import com.unboundid.ldap.sdk.unboundidds.monitors.MonitorEntry;
import com.unboundid.ldap.sdk.unboundidds.monitors.MonitorMessages;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class HostSystemRecentCPUAndMemoryMonitorEntry
extends MonitorEntry {
    @NotNull
    static final String HOST_SYSTEM_RECENT_CPU_AND_MEMORY_MONITOR_OC = "ds-host-system-cpu-memory-monitor-entry";
    @NotNull
    private static final String ATTR_RECENT_CPU_IDLE = "recent-cpu-idle";
    @NotNull
    private static final String ATTR_RECENT_CPU_IOWAIT = "recent-cpu-iowait";
    @NotNull
    private static final String ATTR_RECENT_CPU_SYSTEM = "recent-cpu-system";
    @NotNull
    private static final String ATTR_RECENT_TOTAL_CPU_BUSY = "recent-cpu-used";
    @NotNull
    private static final String ATTR_RECENT_CPU_USER = "recent-cpu-user";
    @NotNull
    private static final String ATTR_RECENT_MEMORY_FREE_GB = "recent-memory-free-gb";
    @NotNull
    private static final String ATTR_RECENT_MEMORY_FREE_PCT = "recent-memory-pct-free";
    @NotNull
    private static final String ATTR_TIMESTAMP = "timestamp";
    @NotNull
    private static final String ATTR_TOTAL_MEMORY_GB = "total-memory-gb";
    private static final long serialVersionUID = -4408434740529394905L;
    @Nullable
    private final Date timestamp = this.getDate("timestamp");
    @Nullable
    private final Double recentCPUIdle = this.getDouble("recent-cpu-idle");
    @Nullable
    private final Double recentCPUIOWait = this.getDouble("recent-cpu-iowait");
    @Nullable
    private final Double recentCPUSystem = this.getDouble("recent-cpu-system");
    @Nullable
    private final Double recentCPUTotalBusy;
    @Nullable
    private final Double recentCPUUser = this.getDouble("recent-cpu-user");
    @Nullable
    private final Double recentMemoryFreeGB;
    @Nullable
    private final Double recentMemoryPercentFree;
    @Nullable
    private final Double totalMemoryGB;

    public HostSystemRecentCPUAndMemoryMonitorEntry(@NotNull Entry entry) {
        super(entry);
        this.recentCPUTotalBusy = this.getDouble(ATTR_RECENT_TOTAL_CPU_BUSY);
        this.recentMemoryFreeGB = this.getDouble(ATTR_RECENT_MEMORY_FREE_GB);
        this.recentMemoryPercentFree = this.getDouble(ATTR_RECENT_MEMORY_FREE_PCT);
        this.totalMemoryGB = this.getDouble(ATTR_TOTAL_MEMORY_GB);
    }

    @Nullable
    public Date getUpdateTime() {
        return this.timestamp;
    }

    @Nullable
    public Double getRecentCPUTotalBusyPercent() {
        return this.recentCPUTotalBusy;
    }

    @Nullable
    public Double getRecentCPUUserPercent() {
        return this.recentCPUUser;
    }

    @Nullable
    public Double getRecentCPUSystemPercent() {
        return this.recentCPUSystem;
    }

    @Nullable
    public Double getRecentCPUIOWaitPercent() {
        return this.recentCPUIOWait;
    }

    @Nullable
    public Double getRecentCPUIdlePercent() {
        return this.recentCPUIdle;
    }

    @Nullable
    public Double getTotalSystemMemoryGB() {
        return this.totalMemoryGB;
    }

    @Nullable
    public Double getRecentSystemMemoryFreeGB() {
        return this.recentMemoryFreeGB;
    }

    @Nullable
    public Double getRecentSystemMemoryPercentFree() {
        return this.recentMemoryPercentFree;
    }

    @Override
    @NotNull
    public String getMonitorDisplayName() {
        return MonitorMessages.INFO_CPU_MEM_MONITOR_DISPNAME.get();
    }

    @Override
    @NotNull
    public String getMonitorDescription() {
        return MonitorMessages.INFO_CPU_MEM_MONITOR_DESC.get();
    }

    @Override
    @NotNull
    public Map<String, MonitorAttribute> getMonitorAttributes() {
        LinkedHashMap<String, MonitorAttribute> attrs = new LinkedHashMap<String, MonitorAttribute>(StaticUtils.computeMapCapacity(9));
        if (this.timestamp != null) {
            HostSystemRecentCPUAndMemoryMonitorEntry.addMonitorAttribute(attrs, ATTR_TIMESTAMP, MonitorMessages.INFO_CPU_MEM_DISPNAME_TIMESTAMP.get(), MonitorMessages.INFO_CPU_MEM_DESC_TIMESTAMP.get(), this.timestamp);
        }
        if (this.recentCPUTotalBusy != null) {
            HostSystemRecentCPUAndMemoryMonitorEntry.addMonitorAttribute(attrs, ATTR_RECENT_TOTAL_CPU_BUSY, MonitorMessages.INFO_CPU_MEM_DISPNAME_RECENT_CPU_TOTAL_BUSY.get(), MonitorMessages.INFO_CPU_MEM_DESC_RECENT_CPU_TOTAL_BUSY.get(), this.recentCPUTotalBusy);
        }
        if (this.recentCPUUser != null) {
            HostSystemRecentCPUAndMemoryMonitorEntry.addMonitorAttribute(attrs, ATTR_RECENT_CPU_USER, MonitorMessages.INFO_CPU_MEM_DISPNAME_RECENT_CPU_USER.get(), MonitorMessages.INFO_CPU_MEM_DESC_RECENT_CPU_USER.get(), this.recentCPUUser);
        }
        if (this.recentCPUSystem != null) {
            HostSystemRecentCPUAndMemoryMonitorEntry.addMonitorAttribute(attrs, ATTR_RECENT_CPU_SYSTEM, MonitorMessages.INFO_CPU_MEM_DISPNAME_RECENT_CPU_SYSTEM.get(), MonitorMessages.INFO_CPU_MEM_DESC_RECENT_CPU_SYSTEM.get(), this.recentCPUSystem);
        }
        if (this.recentCPUIOWait != null) {
            HostSystemRecentCPUAndMemoryMonitorEntry.addMonitorAttribute(attrs, ATTR_RECENT_CPU_IOWAIT, MonitorMessages.INFO_CPU_MEM_DISPNAME_RECENT_CPU_IOWAIT.get(), MonitorMessages.INFO_CPU_MEM_DESC_RECENT_CPU_IOWAIT.get(), this.recentCPUIOWait);
        }
        if (this.recentCPUIdle != null) {
            HostSystemRecentCPUAndMemoryMonitorEntry.addMonitorAttribute(attrs, ATTR_RECENT_CPU_IDLE, MonitorMessages.INFO_CPU_MEM_DISPNAME_RECENT_CPU_IDLE.get(), MonitorMessages.INFO_CPU_MEM_DESC_RECENT_CPU_IDLE.get(), this.recentCPUIdle);
        }
        if (this.totalMemoryGB != null) {
            HostSystemRecentCPUAndMemoryMonitorEntry.addMonitorAttribute(attrs, ATTR_TOTAL_MEMORY_GB, MonitorMessages.INFO_CPU_MEM_DISPNAME_TOTAL_MEM.get(), MonitorMessages.INFO_CPU_MEM_DESC_TOTAL_MEM.get(), this.totalMemoryGB);
        }
        if (this.recentMemoryFreeGB != null) {
            HostSystemRecentCPUAndMemoryMonitorEntry.addMonitorAttribute(attrs, ATTR_RECENT_MEMORY_FREE_GB, MonitorMessages.INFO_CPU_MEM_DISPNAME_FREE_MEM_GB.get(), MonitorMessages.INFO_CPU_MEM_DESC_FREE_MEM_GB.get(), this.recentMemoryFreeGB);
        }
        if (this.recentMemoryPercentFree != null) {
            HostSystemRecentCPUAndMemoryMonitorEntry.addMonitorAttribute(attrs, ATTR_RECENT_MEMORY_FREE_PCT, MonitorMessages.INFO_CPU_MEM_DISPNAME_FREE_MEM_PCT.get(), MonitorMessages.INFO_CPU_MEM_DESC_FREE_MEM_PCT.get(), this.recentMemoryPercentFree);
        }
        return Collections.unmodifiableMap(attrs);
    }
}

