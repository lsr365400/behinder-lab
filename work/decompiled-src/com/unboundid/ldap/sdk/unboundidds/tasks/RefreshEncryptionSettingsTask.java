/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.tasks;

import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.unboundidds.tasks.FailedDependencyAction;
import com.unboundid.ldap.sdk.unboundidds.tasks.Task;
import com.unboundid.ldap.sdk.unboundidds.tasks.TaskException;
import com.unboundid.ldap.sdk.unboundidds.tasks.TaskMessages;
import com.unboundid.ldap.sdk.unboundidds.tasks.TaskProperty;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class RefreshEncryptionSettingsTask
extends Task {
    @NotNull
    static final String REFRESH_ENCRYPTION_SETTINGS_TASK_CLASS = "com.unboundid.directory.server.tasks.RefreshEncryptionSettingsTask";
    @NotNull
    private static final String OC_REFRESH_ENCRYPTION_SETTINGS_TASK = "ds-task-refresh-encryption-settings";
    private static final long serialVersionUID = -2469450547006114721L;

    public RefreshEncryptionSettingsTask() {
        this(null, null, null, null, null, null);
    }

    public RefreshEncryptionSettingsTask(@Nullable String taskID) {
        this(taskID, null, null, null, null, null);
    }

    public RefreshEncryptionSettingsTask(@Nullable String taskID, @Nullable Date scheduledStartTime, @Nullable List<String> dependencyIDs, @Nullable FailedDependencyAction failedDependencyAction, @Nullable List<String> notifyOnCompletion, @Nullable List<String> notifyOnError) {
        this(taskID, scheduledStartTime, dependencyIDs, failedDependencyAction, null, notifyOnCompletion, null, notifyOnError, null, null, null);
    }

    public RefreshEncryptionSettingsTask(@Nullable String taskID, @Nullable Date scheduledStartTime, @Nullable List<String> dependencyIDs, @Nullable FailedDependencyAction failedDependencyAction, @Nullable List<String> notifyOnStart, @Nullable List<String> notifyOnCompletion, @Nullable List<String> notifyOnSuccess, @Nullable List<String> notifyOnError, @Nullable Boolean alertOnStart, @Nullable Boolean alertOnSuccess, @Nullable Boolean alertOnError) {
        super(taskID, REFRESH_ENCRYPTION_SETTINGS_TASK_CLASS, scheduledStartTime, dependencyIDs, failedDependencyAction, notifyOnStart, notifyOnCompletion, notifyOnSuccess, notifyOnError, alertOnStart, alertOnSuccess, alertOnError);
    }

    public RefreshEncryptionSettingsTask(@NotNull Entry entry) throws TaskException {
        super(entry);
    }

    public RefreshEncryptionSettingsTask(@NotNull Map<TaskProperty, List<Object>> properties) throws TaskException {
        super(REFRESH_ENCRYPTION_SETTINGS_TASK_CLASS, properties);
    }

    @Override
    @NotNull
    public String getTaskName() {
        return TaskMessages.INFO_TASK_NAME_REFRESH_ENCRYPTION_SETTINGS.get();
    }

    @Override
    @NotNull
    public String getTaskDescription() {
        return TaskMessages.INFO_TASK_DESCRIPTION_REFRESH_ENCRYPTION_SETTINGS.get();
    }

    @Override
    @NotNull
    protected List<String> getAdditionalObjectClasses() {
        return Collections.singletonList(OC_REFRESH_ENCRYPTION_SETTINGS_TASK);
    }
}

