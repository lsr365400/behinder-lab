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
public final class SynchronizeEncryptionSettingsTask
extends Task {
    @NotNull
    static final String SYNCHRONIZE_ENCRYPTION_SETTINGS_TASK_CLASS = "com.unboundid.directory.server.crypto.SynchronizeEncryptionSettingsTask";
    @NotNull
    private static final String OC_SYNCHRONIZE_ENCRYPTION_SETTINGS_TASK = "ds-task-synchronize-encryption-settings";
    private static final long serialVersionUID = 5176601759135180183L;

    public SynchronizeEncryptionSettingsTask() {
        this(null, null, null, null, null, null);
    }

    public SynchronizeEncryptionSettingsTask(@Nullable String taskID) {
        this(taskID, null, null, null, null, null);
    }

    public SynchronizeEncryptionSettingsTask(@Nullable String taskID, @Nullable Date scheduledStartTime, @Nullable List<String> dependencyIDs, @Nullable FailedDependencyAction failedDependencyAction, @Nullable List<String> notifyOnCompletion, @Nullable List<String> notifyOnError) {
        this(taskID, scheduledStartTime, dependencyIDs, failedDependencyAction, null, notifyOnCompletion, null, notifyOnError, null, null, null);
    }

    public SynchronizeEncryptionSettingsTask(@Nullable String taskID, @Nullable Date scheduledStartTime, @Nullable List<String> dependencyIDs, @Nullable FailedDependencyAction failedDependencyAction, @Nullable List<String> notifyOnStart, @Nullable List<String> notifyOnCompletion, @Nullable List<String> notifyOnSuccess, @Nullable List<String> notifyOnError, @Nullable Boolean alertOnStart, @Nullable Boolean alertOnSuccess, @Nullable Boolean alertOnError) {
        super(taskID, SYNCHRONIZE_ENCRYPTION_SETTINGS_TASK_CLASS, scheduledStartTime, dependencyIDs, failedDependencyAction, notifyOnStart, notifyOnCompletion, notifyOnSuccess, notifyOnError, alertOnStart, alertOnSuccess, alertOnError);
    }

    public SynchronizeEncryptionSettingsTask(@NotNull Entry entry) throws TaskException {
        super(entry);
    }

    public SynchronizeEncryptionSettingsTask(@NotNull Map<TaskProperty, List<Object>> properties) throws TaskException {
        super(SYNCHRONIZE_ENCRYPTION_SETTINGS_TASK_CLASS, properties);
    }

    @Override
    @NotNull
    public String getTaskName() {
        return TaskMessages.INFO_TASK_NAME_SYNCHRONIZE_ENCRYPTION_SETTINGS.get();
    }

    @Override
    @NotNull
    public String getTaskDescription() {
        return TaskMessages.INFO_TASK_DESCRIPTION_SYNCHRONIZE_ENCRYPTION_SETTINGS.get();
    }

    @Override
    @NotNull
    protected List<String> getAdditionalObjectClasses() {
        return Collections.singletonList(OC_SYNCHRONIZE_ENCRYPTION_SETTINGS_TASK);
    }
}

