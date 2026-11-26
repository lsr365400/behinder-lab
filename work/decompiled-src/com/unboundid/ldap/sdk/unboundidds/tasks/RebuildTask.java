/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.tasks;

import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.unboundidds.tasks.FailedDependencyAction;
import com.unboundid.ldap.sdk.unboundidds.tasks.Task;
import com.unboundid.ldap.sdk.unboundidds.tasks.TaskException;
import com.unboundid.ldap.sdk.unboundidds.tasks.TaskMessages;
import com.unboundid.ldap.sdk.unboundidds.tasks.TaskProperty;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class RebuildTask
extends Task {
    @NotNull
    static final String REBUILD_TASK_CLASS = "com.unboundid.directory.server.tasks.RebuildTask";
    @NotNull
    private static final String ATTR_BASE_DN = "ds-task-rebuild-base-dn";
    @NotNull
    private static final String ATTR_INDEX = "ds-task-rebuild-index";
    @NotNull
    private static final String ATTR_MAX_THREADS = "ds-task-rebuild-max-threads";
    @NotNull
    private static final String OC_REBUILD_TASK = "ds-task-rebuild";
    @NotNull
    private static final TaskProperty PROPERTY_BASE_DN = new TaskProperty("ds-task-rebuild-base-dn", TaskMessages.INFO_DISPLAY_NAME_BASE_DN_REBUILD.get(), TaskMessages.INFO_DESCRIPTION_BASE_DN_REBUILD.get(), String.class, true, false, false);
    @NotNull
    private static final TaskProperty PROPERTY_INDEX = new TaskProperty("ds-task-rebuild-index", TaskMessages.INFO_DISPLAY_NAME_INDEX_REBUILD.get(), TaskMessages.INFO_DESCRIPTION_INDEX_REBUILD.get(), String.class, true, true, false);
    @NotNull
    private static final TaskProperty PROPERTY_MAX_THREADS = new TaskProperty("ds-task-rebuild-max-threads", TaskMessages.INFO_DISPLAY_NAME_MAX_THREADS_REBUILD.get(), TaskMessages.INFO_DESCRIPTION_MAX_THREADS_REBUILD.get(), Long.class, false, false, true);
    private static final long serialVersionUID = 6015907901926792443L;
    private final int maxThreads;
    @NotNull
    private final String baseDN;
    @NotNull
    private final List<String> indexes;

    public RebuildTask() {
        this.baseDN = null;
        this.maxThreads = -1;
        this.indexes = null;
    }

    public RebuildTask(@Nullable String taskID, @NotNull String baseDN, @NotNull List<String> indexes) {
        this(taskID, baseDN, indexes, -1, null, null, null, null, null);
    }

    public RebuildTask(@Nullable String taskID, @NotNull String baseDN, @NotNull List<String> indexes, int maxThreads, @Nullable Date scheduledStartTime, @Nullable List<String> dependencyIDs, @Nullable FailedDependencyAction failedDependencyAction, @Nullable List<String> notifyOnCompletion, @Nullable List<String> notifyOnError) {
        this(taskID, baseDN, indexes, maxThreads, scheduledStartTime, dependencyIDs, failedDependencyAction, null, notifyOnCompletion, null, notifyOnError, null, null, null);
    }

    public RebuildTask(@Nullable String taskID, @NotNull String baseDN, @NotNull List<String> indexes, int maxThreads, @Nullable Date scheduledStartTime, @Nullable List<String> dependencyIDs, @Nullable FailedDependencyAction failedDependencyAction, @Nullable List<String> notifyOnStart, @Nullable List<String> notifyOnCompletion, @Nullable List<String> notifyOnSuccess, @Nullable List<String> notifyOnError, @Nullable Boolean alertOnStart, @Nullable Boolean alertOnSuccess, @Nullable Boolean alertOnError) {
        super(taskID, REBUILD_TASK_CLASS, scheduledStartTime, dependencyIDs, failedDependencyAction, notifyOnStart, notifyOnCompletion, notifyOnSuccess, notifyOnError, alertOnStart, alertOnSuccess, alertOnError);
        Validator.ensureNotNull(baseDN, indexes);
        Validator.ensureFalse(indexes.isEmpty(), "RebuildTask.indexes must not be empty.");
        this.baseDN = baseDN;
        this.indexes = Collections.unmodifiableList(indexes);
        this.maxThreads = maxThreads;
    }

    public RebuildTask(@NotNull Entry entry) throws TaskException {
        super(entry);
        this.baseDN = entry.getAttributeValue(ATTR_BASE_DN);
        if (this.baseDN == null) {
            throw new TaskException(TaskMessages.ERR_REBUILD_TASK_NO_BASE_DN.get(this.getTaskEntryDN()));
        }
        String[] indexArray = entry.getAttributeValues(ATTR_INDEX);
        if (indexArray == null || indexArray.length == 0) {
            throw new TaskException(TaskMessages.ERR_REBUILD_TASK_NO_INDEXES.get(this.getTaskEntryDN()));
        }
        this.indexes = Collections.unmodifiableList(Arrays.asList(indexArray));
        String threadsStr = entry.getAttributeValue(ATTR_MAX_THREADS);
        if (threadsStr == null) {
            this.maxThreads = -1;
        } else {
            try {
                this.maxThreads = Integer.parseInt(threadsStr);
            } catch (Exception e) {
                Debug.debugException(e);
                throw new TaskException(TaskMessages.ERR_REBUILD_TASK_INVALID_MAX_THREADS.get(this.getTaskEntryDN(), threadsStr), e);
            }
        }
    }

    public RebuildTask(@NotNull Map<TaskProperty, List<Object>> properties) throws TaskException {
        super(REBUILD_TASK_CLASS, properties);
        long t2 = -1L;
        String b = null;
        String[] i = null;
        for (Map.Entry<TaskProperty, List<Object>> entry : properties.entrySet()) {
            TaskProperty p = entry.getKey();
            String attrName = p.getAttributeName();
            List<Object> values2 = entry.getValue();
            if (attrName.equalsIgnoreCase(ATTR_BASE_DN)) {
                b = RebuildTask.parseString(p, values2, b);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_INDEX)) {
                i = RebuildTask.parseStrings(p, values2, i);
                continue;
            }
            if (!attrName.equalsIgnoreCase(ATTR_MAX_THREADS)) continue;
            t2 = RebuildTask.parseLong(p, values2, t2);
        }
        if (b == null) {
            throw new TaskException(TaskMessages.ERR_REBUILD_TASK_NO_BASE_DN.get(this.getTaskEntryDN()));
        }
        if (i == null) {
            throw new TaskException(TaskMessages.ERR_REBUILD_TASK_NO_INDEXES.get(this.getTaskEntryDN()));
        }
        this.baseDN = b;
        this.indexes = Collections.unmodifiableList(Arrays.asList(i));
        this.maxThreads = (int)t2;
    }

    @Override
    @NotNull
    public String getTaskName() {
        return TaskMessages.INFO_TASK_NAME_REBUILD.get();
    }

    @Override
    @NotNull
    public String getTaskDescription() {
        return TaskMessages.INFO_TASK_DESCRIPTION_REBUILD.get();
    }

    @NotNull
    public String getBaseDN() {
        return this.baseDN;
    }

    @NotNull
    public List<String> getIndexNames() {
        return this.indexes;
    }

    public int getMaxRebuildThreads() {
        return this.maxThreads;
    }

    @Override
    @NotNull
    protected List<String> getAdditionalObjectClasses() {
        return Collections.singletonList(OC_REBUILD_TASK);
    }

    @Override
    @NotNull
    protected List<Attribute> getAdditionalAttributes() {
        ArrayList<Attribute> attrs = new ArrayList<Attribute>(3);
        attrs.add(new Attribute(ATTR_BASE_DN, this.baseDN));
        attrs.add(new Attribute(ATTR_INDEX, this.indexes));
        if (this.maxThreads > 0) {
            attrs.add(new Attribute(ATTR_MAX_THREADS, String.valueOf(this.maxThreads)));
        }
        return attrs;
    }

    @Override
    @NotNull
    public List<TaskProperty> getTaskSpecificProperties() {
        List<TaskProperty> propList = Arrays.asList(PROPERTY_BASE_DN, PROPERTY_INDEX, PROPERTY_MAX_THREADS);
        return Collections.unmodifiableList(propList);
    }

    @Override
    @NotNull
    public Map<TaskProperty, List<Object>> getTaskPropertyValues() {
        LinkedHashMap<TaskProperty, List<Object>> props = new LinkedHashMap<TaskProperty, List<Object>>(StaticUtils.computeMapCapacity(10));
        props.put(PROPERTY_BASE_DN, Collections.singletonList(this.baseDN));
        props.put(PROPERTY_INDEX, Collections.unmodifiableList(this.indexes));
        props.put(PROPERTY_MAX_THREADS, Collections.singletonList(Long.valueOf(this.maxThreads)));
        props.putAll(super.getTaskPropertyValues());
        return Collections.unmodifiableMap(props);
    }
}

