/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.tasks;

import com.unboundid.ldap.sdk.unboundidds.tasks.CollectSupportDataSecurityLevel;
import com.unboundid.ldap.sdk.unboundidds.tasks.CollectSupportDataTask;
import com.unboundid.ldap.sdk.unboundidds.tasks.FailedDependencyAction;
import com.unboundid.ldap.sdk.unboundidds.tasks.TaskException;
import com.unboundid.util.Debug;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.args.ArgumentException;
import com.unboundid.util.args.DurationArgument;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class CollectSupportDataTaskProperties
implements Serializable {
    private static final long serialVersionUID = 1424492798476859173L;
    @Nullable
    private Boolean alertOnError;
    @Nullable
    private Boolean alertOnStart;
    @Nullable
    private Boolean alertOnSuccess;
    @Nullable
    private Boolean includeBinaryFiles;
    @Nullable
    private Boolean includeExpensiveData;
    @Nullable
    private Boolean includeExtensionSource;
    @Nullable
    private Boolean includeReplicationStateDump;
    @Nullable
    private Boolean useSequentialMode;
    @Nullable
    private CollectSupportDataSecurityLevel securityLevel;
    @Nullable
    private Date scheduledStartTime;
    @Nullable
    private FailedDependencyAction failedDependencyAction;
    @Nullable
    private Integer jstackCount;
    @Nullable
    private Integer logFileHeadCollectionSizeKB;
    @Nullable
    private Integer logFileTailCollectionSizeKB;
    @Nullable
    private Integer reportCount;
    @Nullable
    private Integer reportIntervalSeconds;
    @Nullable
    private Integer retainPreviousSupportDataArchiveCount;
    @NotNull
    private final List<String> dependencyIDs;
    @NotNull
    private final List<String> notifyOnCompletion;
    @NotNull
    private final List<String> notifyOnError;
    @NotNull
    private final List<String> notifyOnStart;
    @NotNull
    private final List<String> notifyOnSuccess;
    @Nullable
    private String comment;
    @Nullable
    private String encryptionPassphraseFile;
    @Nullable
    private String logDuration;
    @Nullable
    private String outputPath;
    @Nullable
    private String retainPreviousSupportDataArchiveAge;
    @Nullable
    private String taskID;

    public CollectSupportDataTaskProperties() {
        this.alertOnError = null;
        this.alertOnStart = null;
        this.alertOnSuccess = null;
        this.includeBinaryFiles = null;
        this.includeExpensiveData = null;
        this.includeExtensionSource = null;
        this.includeReplicationStateDump = null;
        this.useSequentialMode = null;
        this.securityLevel = null;
        this.scheduledStartTime = null;
        this.failedDependencyAction = null;
        this.jstackCount = null;
        this.logFileHeadCollectionSizeKB = null;
        this.logFileTailCollectionSizeKB = null;
        this.reportCount = null;
        this.reportIntervalSeconds = null;
        this.retainPreviousSupportDataArchiveCount = null;
        this.dependencyIDs = new ArrayList<String>(5);
        this.notifyOnCompletion = new ArrayList<String>(5);
        this.notifyOnError = new ArrayList<String>(5);
        this.notifyOnStart = new ArrayList<String>(5);
        this.notifyOnSuccess = new ArrayList<String>(5);
        this.comment = null;
        this.encryptionPassphraseFile = null;
        this.logDuration = null;
        this.outputPath = null;
        this.retainPreviousSupportDataArchiveAge = null;
        this.taskID = null;
    }

    public CollectSupportDataTaskProperties(@NotNull CollectSupportDataTaskProperties properties) {
        this.alertOnError = properties.getAlertOnError();
        this.alertOnStart = properties.getAlertOnStart();
        this.alertOnSuccess = properties.getAlertOnSuccess();
        this.includeBinaryFiles = properties.getIncludeBinaryFiles();
        this.includeExpensiveData = properties.getIncludeExpensiveData();
        this.includeExtensionSource = properties.getIncludeExtensionSource();
        this.includeReplicationStateDump = properties.getIncludeReplicationStateDump();
        this.useSequentialMode = properties.getUseSequentialMode();
        this.securityLevel = properties.getSecurityLevel();
        this.scheduledStartTime = properties.getScheduledStartTime();
        this.failedDependencyAction = properties.getFailedDependencyAction();
        this.jstackCount = properties.getJStackCount();
        this.logFileHeadCollectionSizeKB = properties.getLogFileHeadCollectionSizeKB();
        this.logFileTailCollectionSizeKB = properties.getLogFileTailCollectionSizeKB();
        this.reportCount = properties.getReportCount();
        this.reportIntervalSeconds = properties.getReportIntervalSeconds();
        this.retainPreviousSupportDataArchiveCount = properties.getRetainPreviousSupportDataArchiveCount();
        this.dependencyIDs = new ArrayList<String>(properties.getDependencyIDs());
        this.notifyOnCompletion = new ArrayList<String>(properties.getNotifyOnCompletion());
        this.notifyOnError = new ArrayList<String>(properties.getNotifyOnError());
        this.notifyOnStart = new ArrayList<String>(properties.getNotifyOnStart());
        this.notifyOnSuccess = new ArrayList<String>(properties.getNotifyOnSuccess());
        this.comment = properties.getComment();
        this.encryptionPassphraseFile = properties.getEncryptionPassphraseFile();
        this.logDuration = properties.getLogDuration();
        this.outputPath = properties.getOutputPath();
        this.retainPreviousSupportDataArchiveAge = properties.getRetainPreviousSupportDataArchiveAge();
        this.taskID = properties.getTaskID();
    }

    public CollectSupportDataTaskProperties(@NotNull CollectSupportDataTask task) {
        this.alertOnError = task.getAlertOnError();
        this.alertOnStart = task.getAlertOnStart();
        this.alertOnSuccess = task.getAlertOnSuccess();
        this.includeBinaryFiles = task.getIncludeBinaryFiles();
        this.includeExpensiveData = task.getIncludeExpensiveData();
        this.includeExtensionSource = task.getIncludeExtensionSource();
        this.includeReplicationStateDump = task.getIncludeReplicationStateDump();
        this.useSequentialMode = task.getUseSequentialMode();
        this.securityLevel = task.getSecurityLevel();
        this.scheduledStartTime = task.getScheduledStartTime();
        this.failedDependencyAction = task.getFailedDependencyAction();
        this.jstackCount = task.getJStackCount();
        this.logFileHeadCollectionSizeKB = task.getLogFileHeadCollectionSizeKB();
        this.logFileTailCollectionSizeKB = task.getLogFileTailCollectionSizeKB();
        this.reportCount = task.getReportCount();
        this.reportIntervalSeconds = task.getReportIntervalSeconds();
        this.retainPreviousSupportDataArchiveCount = task.getRetainPreviousSupportDataArchiveCount();
        this.dependencyIDs = new ArrayList<String>(task.getDependencyIDs());
        this.notifyOnCompletion = new ArrayList<String>(task.getNotifyOnCompletionAddresses());
        this.notifyOnError = new ArrayList<String>(task.getNotifyOnErrorAddresses());
        this.notifyOnStart = new ArrayList<String>(task.getNotifyOnStartAddresses());
        this.notifyOnSuccess = new ArrayList<String>(task.getNotifyOnSuccessAddresses());
        this.comment = task.getComment();
        this.encryptionPassphraseFile = task.getEncryptionPassphraseFile();
        this.logDuration = task.getLogDuration();
        this.outputPath = task.getOutputPath();
        this.retainPreviousSupportDataArchiveAge = task.getRetainPreviousSupportDataArchiveAge();
        this.taskID = task.getTaskID();
    }

    @Nullable
    public String getOutputPath() {
        return this.outputPath;
    }

    public void setOutputPath(@Nullable String outputPath) {
        this.outputPath = outputPath;
    }

    @Nullable
    public String getEncryptionPassphraseFile() {
        return this.encryptionPassphraseFile;
    }

    public void setEncryptionPassphraseFile(@Nullable String encryptionPassphraseFile) {
        this.encryptionPassphraseFile = encryptionPassphraseFile;
    }

    @Nullable
    public Boolean getIncludeExpensiveData() {
        return this.includeExpensiveData;
    }

    public void setIncludeExpensiveData(@Nullable Boolean includeExpensiveData) {
        this.includeExpensiveData = includeExpensiveData;
    }

    @Nullable
    public Boolean getIncludeReplicationStateDump() {
        return this.includeReplicationStateDump;
    }

    public void setIncludeReplicationStateDump(@Nullable Boolean includeReplicationStateDump) {
        this.includeReplicationStateDump = includeReplicationStateDump;
    }

    @Nullable
    public Boolean getIncludeBinaryFiles() {
        return this.includeBinaryFiles;
    }

    public void setIncludeBinaryFiles(@Nullable Boolean includeBinaryFiles) {
        this.includeBinaryFiles = includeBinaryFiles;
    }

    @Nullable
    public Boolean getIncludeExtensionSource() {
        return this.includeExtensionSource;
    }

    public void setIncludeExtensionSource(@Nullable Boolean includeExtensionSource) {
        this.includeExtensionSource = includeExtensionSource;
    }

    @Nullable
    public Boolean getUseSequentialMode() {
        return this.useSequentialMode;
    }

    public void setUseSequentialMode(@Nullable Boolean useSequentialMode) {
        this.useSequentialMode = useSequentialMode;
    }

    @Nullable
    public CollectSupportDataSecurityLevel getSecurityLevel() {
        return this.securityLevel;
    }

    public void setSecurityLevel(@Nullable CollectSupportDataSecurityLevel securityLevel) {
        this.securityLevel = securityLevel;
    }

    @Nullable
    public Integer getReportCount() {
        return this.reportCount;
    }

    public void setReportCount(@Nullable Integer reportCount) {
        this.reportCount = reportCount;
    }

    @Nullable
    public Integer getReportIntervalSeconds() {
        return this.reportIntervalSeconds;
    }

    public void setReportIntervalSeconds(@Nullable Integer reportIntervalSeconds) {
        this.reportIntervalSeconds = reportIntervalSeconds;
    }

    @Nullable
    public Integer getJStackCount() {
        return this.jstackCount;
    }

    public void setJStackCount(@Nullable Integer jstackCount) {
        this.jstackCount = jstackCount;
    }

    @Nullable
    public String getLogDuration() {
        return this.logDuration;
    }

    @Nullable
    public Long getLogDurationMillis() throws TaskException {
        if (this.logDuration == null) {
            return null;
        }
        try {
            return DurationArgument.parseDuration(this.logDuration, TimeUnit.MILLISECONDS);
        } catch (ArgumentException e) {
            Debug.debugException(e);
            throw new TaskException(e.getMessage(), e);
        }
    }

    public void setLogDuration(@Nullable String logDuration) throws TaskException {
        if (logDuration == null) {
            this.logDuration = null;
        } else {
            try {
                DurationArgument.parseDuration(logDuration, TimeUnit.MILLISECONDS);
                this.logDuration = logDuration;
            } catch (ArgumentException e) {
                Debug.debugException(e);
                throw new TaskException(e.getMessage(), e);
            }
        }
    }

    public void setLogDurationMillis(@Nullable Long logDurationMillis) {
        this.logDuration = logDurationMillis == null ? null : DurationArgument.nanosToDuration(TimeUnit.MILLISECONDS.toNanos(logDurationMillis));
    }

    @Nullable
    public Integer getLogFileHeadCollectionSizeKB() {
        return this.logFileHeadCollectionSizeKB;
    }

    public void setLogFileHeadCollectionSizeKB(@Nullable Integer logFileHeadCollectionSizeKB) {
        this.logFileHeadCollectionSizeKB = logFileHeadCollectionSizeKB;
    }

    @Nullable
    public Integer getLogFileTailCollectionSizeKB() {
        return this.logFileTailCollectionSizeKB;
    }

    public void setLogFileTailCollectionSizeKB(@Nullable Integer logFileTailCollectionSizeKB) {
        this.logFileTailCollectionSizeKB = logFileTailCollectionSizeKB;
    }

    @Nullable
    public String getComment() {
        return this.comment;
    }

    public void setComment(@Nullable String comment) {
        this.comment = comment;
    }

    @Nullable
    public Integer getRetainPreviousSupportDataArchiveCount() {
        return this.retainPreviousSupportDataArchiveCount;
    }

    public void setRetainPreviousSupportDataArchiveCount(@Nullable Integer retainPreviousSupportDataArchiveCount) {
        this.retainPreviousSupportDataArchiveCount = retainPreviousSupportDataArchiveCount;
    }

    @Nullable
    public String getRetainPreviousSupportDataArchiveAge() {
        return this.retainPreviousSupportDataArchiveAge;
    }

    @Nullable
    public Long getRetainPreviousSupportDataArchiveAgeMillis() throws TaskException {
        if (this.retainPreviousSupportDataArchiveAge == null) {
            return null;
        }
        try {
            return DurationArgument.parseDuration(this.retainPreviousSupportDataArchiveAge, TimeUnit.MILLISECONDS);
        } catch (ArgumentException e) {
            Debug.debugException(e);
            throw new TaskException(e.getMessage(), e);
        }
    }

    public void setRetainPreviousSupportDataArchiveAge(@Nullable String retainPreviousSupportDataArchiveAge) throws TaskException {
        if (retainPreviousSupportDataArchiveAge == null) {
            this.retainPreviousSupportDataArchiveAge = null;
        } else {
            try {
                DurationArgument.parseDuration(retainPreviousSupportDataArchiveAge, TimeUnit.MILLISECONDS);
                this.retainPreviousSupportDataArchiveAge = retainPreviousSupportDataArchiveAge;
            } catch (ArgumentException e) {
                Debug.debugException(e);
                throw new TaskException(e.getMessage(), e);
            }
        }
    }

    public void setRetainPreviousSupportDataArchiveAgeMillis(@Nullable Long retainPreviousSupportDataArchiveAgeMillis) {
        this.retainPreviousSupportDataArchiveAge = retainPreviousSupportDataArchiveAgeMillis == null ? null : DurationArgument.nanosToDuration(TimeUnit.MILLISECONDS.toNanos(retainPreviousSupportDataArchiveAgeMillis));
    }

    @Nullable
    public String getTaskID() {
        return this.taskID;
    }

    public void setTaskID(@Nullable String taskID) {
        this.taskID = taskID;
    }

    @Nullable
    public Date getScheduledStartTime() {
        return this.scheduledStartTime;
    }

    public void setScheduledStartTime(@Nullable Date scheduledStartTime) {
        this.scheduledStartTime = scheduledStartTime;
    }

    @NotNull
    public List<String> getDependencyIDs() {
        return new ArrayList<String>(this.dependencyIDs);
    }

    public void setDependencyIDs(@Nullable List<String> dependencyIDs) {
        this.dependencyIDs.clear();
        if (dependencyIDs != null) {
            this.dependencyIDs.addAll(dependencyIDs);
        }
    }

    @Nullable
    public FailedDependencyAction getFailedDependencyAction() {
        return this.failedDependencyAction;
    }

    public void setFailedDependencyAction(@Nullable FailedDependencyAction failedDependencyAction) {
        this.failedDependencyAction = failedDependencyAction;
    }

    @NotNull
    public List<String> getNotifyOnStart() {
        return new ArrayList<String>(this.notifyOnStart);
    }

    public void setNotifyOnStart(@Nullable List<String> notifyOnStart) {
        this.notifyOnStart.clear();
        if (notifyOnStart != null) {
            this.notifyOnStart.addAll(notifyOnStart);
        }
    }

    @NotNull
    public List<String> getNotifyOnCompletion() {
        return new ArrayList<String>(this.notifyOnCompletion);
    }

    public void setNotifyOnCompletion(@Nullable List<String> notifyOnCompletion) {
        this.notifyOnCompletion.clear();
        if (notifyOnCompletion != null) {
            this.notifyOnCompletion.addAll(notifyOnCompletion);
        }
    }

    @NotNull
    public List<String> getNotifyOnSuccess() {
        return new ArrayList<String>(this.notifyOnSuccess);
    }

    public void setNotifyOnSuccess(@Nullable List<String> notifyOnSuccess) {
        this.notifyOnSuccess.clear();
        if (notifyOnSuccess != null) {
            this.notifyOnSuccess.addAll(notifyOnSuccess);
        }
    }

    @NotNull
    public List<String> getNotifyOnError() {
        return new ArrayList<String>(this.notifyOnError);
    }

    public void setNotifyOnError(@Nullable List<String> notifyOnError) {
        this.notifyOnError.clear();
        if (notifyOnError != null) {
            this.notifyOnError.addAll(notifyOnError);
        }
    }

    @Nullable
    public Boolean getAlertOnStart() {
        return this.alertOnStart;
    }

    public void setAlertOnStart(@Nullable Boolean alertOnStart) {
        this.alertOnStart = alertOnStart;
    }

    @Nullable
    public Boolean getAlertOnSuccess() {
        return this.alertOnSuccess;
    }

    public void setAlertOnSuccess(@Nullable Boolean alertOnSuccess) {
        this.alertOnSuccess = alertOnSuccess;
    }

    @Nullable
    public Boolean getAlertOnError() {
        return this.alertOnError;
    }

    public void setAlertOnError(@Nullable Boolean alertOnError) {
        this.alertOnError = alertOnError;
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("CollectSupportDataArchiveProperties(");
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "taskID", this.taskID);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "outputPath", this.outputPath);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "encryptionPassphraseFile", this.encryptionPassphraseFile);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "includeExpensiveData", this.includeExpensiveData);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "includeReplicationStateDump", this.includeReplicationStateDump);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "includeBinaryFiles", this.includeBinaryFiles);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "includeExtensionSource", this.includeExtensionSource);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "securityLevel", (Object)this.securityLevel);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "useSequentialMode", this.useSequentialMode);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "reportCount", this.reportCount);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "reportIntervalSeconds", this.reportIntervalSeconds);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "jstackCount", this.jstackCount);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "logDuration", this.logDuration);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "logFileHeadCollectionSizeKB", this.logFileHeadCollectionSizeKB);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "logFileTailCollectionSizeKB", this.logFileTailCollectionSizeKB);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "comment", this.comment);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "retainPreviousSupportDataArchiveCount", this.retainPreviousSupportDataArchiveCount);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "retainPreviousSupportDataArchiveAge", this.retainPreviousSupportDataArchiveAge);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "scheduledStartTime", this.scheduledStartTime);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "dependencyIDs", this.dependencyIDs);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "failedDependencyAction", (Object)this.failedDependencyAction);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "notifyOnStart", this.notifyOnStart);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "notifyOnCompletion", this.notifyOnCompletion);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "notifyOnSuccess", this.notifyOnSuccess);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "notifyOnError", this.notifyOnError);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "alertOnStart", this.alertOnStart);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "alertOnSuccess", this.alertOnSuccess);
        CollectSupportDataTaskProperties.appendNameValuePair(buffer, "alertOnError", this.alertOnError);
        buffer.append(')');
    }

    private static void appendNameValuePair(@NotNull StringBuilder buffer, @NotNull String name, @Nullable Object value) {
        if (value == null) {
            return;
        }
        if (buffer.length() > 0 && buffer.charAt(buffer.length() - 1) != '(') {
            buffer.append(", ");
        }
        buffer.append(name);
        buffer.append("='");
        buffer.append(value);
        buffer.append('\'');
    }

    private static void appendNameValuePair(@NotNull StringBuilder buffer, @NotNull String name, @Nullable List<String> values2) {
        if (values2 == null || values2.isEmpty()) {
            return;
        }
        if (buffer.length() > 0 && buffer.charAt(buffer.length() - 1) != '(') {
            buffer.append(", ");
        }
        buffer.append(name);
        buffer.append("={ ");
        Iterator<String> iterator2 = values2.iterator();
        while (iterator2.hasNext()) {
            buffer.append('\'');
            buffer.append(iterator2.next());
            buffer.append('\'');
            if (!iterator2.hasNext()) continue;
            buffer.append(", ");
        }
        buffer.append('}');
    }
}

