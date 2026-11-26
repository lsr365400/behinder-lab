/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.monitors;

import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.unboundidds.monitors.GaugeMonitorEntry;
import com.unboundid.ldap.sdk.unboundidds.monitors.MonitorAttribute;
import com.unboundid.ldap.sdk.unboundidds.monitors.MonitorMessages;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class IndicatorGaugeMonitorEntry
extends GaugeMonitorEntry {
    @NotNull
    static final String INDICATOR_GAUGE_MONITOR_OC = "ds-indicator-gauge-monitor-entry";
    private static final long serialVersionUID = 6487368235968435879L;
    @NotNull
    private final List<String> observedValues;
    @Nullable
    private final String currentValue = this.getString("value");
    @Nullable
    private final String previousValue = this.getString("previous-value");

    public IndicatorGaugeMonitorEntry(@NotNull Entry entry) {
        super(entry);
        String observedValuesStr = this.getString("observed-values");
        if (observedValuesStr == null) {
            this.observedValues = Collections.emptyList();
        } else {
            ArrayList<String> valueList = new ArrayList<String>(10);
            StringTokenizer tokenizer = new StringTokenizer(observedValuesStr, ",");
            while (tokenizer.hasMoreTokens()) {
                valueList.add(tokenizer.nextToken());
            }
            this.observedValues = Collections.unmodifiableList(valueList);
        }
    }

    @Nullable
    public String getCurrentValue() {
        return this.currentValue;
    }

    @Nullable
    public String getPreviousValue() {
        return this.previousValue;
    }

    @NotNull
    public List<String> getObservedValues() {
        return this.observedValues;
    }

    @Override
    @NotNull
    public String getMonitorDisplayName() {
        return MonitorMessages.INFO_INDICATOR_GAUGE_MONITOR_DISPNAME.get();
    }

    @Override
    @NotNull
    public String getMonitorDescription() {
        return MonitorMessages.INFO_INDICATOR_GAUGE_MONITOR_DESC.get();
    }

    @Override
    @NotNull
    public Map<String, MonitorAttribute> getMonitorAttributes() {
        Map<String, MonitorAttribute> superAttributes = super.getMonitorAttributes();
        LinkedHashMap<String, MonitorAttribute> attrs = new LinkedHashMap<String, MonitorAttribute>(StaticUtils.computeMapCapacity(superAttributes.size() + 3));
        attrs.putAll(superAttributes);
        if (this.currentValue != null) {
            IndicatorGaugeMonitorEntry.addMonitorAttribute(attrs, "value", MonitorMessages.INFO_INDICATOR_GAUGE_DISPNAME_CURRENT_VALUE.get(), MonitorMessages.INFO_INDICATOR_GAUGE_DESC_CURRENT_VALUE.get(), this.currentValue);
        }
        if (this.previousValue != null) {
            IndicatorGaugeMonitorEntry.addMonitorAttribute(attrs, "previous-value", MonitorMessages.INFO_INDICATOR_GAUGE_DISPNAME_PREVIOUS_VALUE.get(), MonitorMessages.INFO_INDICATOR_GAUGE_DESC_PREVIOUS_VALUE.get(), this.previousValue);
        }
        if (!this.observedValues.isEmpty()) {
            IndicatorGaugeMonitorEntry.addMonitorAttribute(attrs, "observed-values", MonitorMessages.INFO_INDICATOR_GAUGE_DISPNAME_OBSERVED_VALUES.get(), MonitorMessages.INFO_INDICATOR_GAUGE_DESC_OBSERVED_VALUES.get(), this.observedValues);
        }
        return Collections.unmodifiableMap(attrs);
    }
}

