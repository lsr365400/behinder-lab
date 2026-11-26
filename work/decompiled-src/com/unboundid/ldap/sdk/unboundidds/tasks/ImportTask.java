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
public final class ImportTask
extends Task {
    @NotNull
    static final String IMPORT_TASK_CLASS = "com.unboundid.directory.server.tasks.ImportTask";
    @NotNull
    private static final String ATTR_APPEND = "ds-task-import-append";
    @NotNull
    private static final String ATTR_BACKEND_ID = "ds-task-import-backend-id";
    @NotNull
    private static final String ATTR_CLEAR_BACKEND = "ds-task-import-clear-backend";
    @NotNull
    private static final String ATTR_ENCRYPTION_PASSPHRASE_FILE = "ds-task-import-encryption-passphrase-file";
    @NotNull
    private static final String ATTR_EXCLUDE_ATTRIBUTE = "ds-task-import-exclude-attribute";
    @NotNull
    private static final String ATTR_EXCLUDE_BRANCH = "ds-task-import-exclude-branch";
    @NotNull
    private static final String ATTR_EXCLUDE_FILTER = "ds-task-import-exclude-filter";
    @NotNull
    private static final String ATTR_INCLUDE_ATTRIBUTE = "ds-task-import-include-attribute";
    @NotNull
    private static final String ATTR_INCLUDE_BRANCH = "ds-task-import-include-branch";
    @NotNull
    private static final String ATTR_INCLUDE_FILTER = "ds-task-import-include-filter";
    @NotNull
    private static final String ATTR_IS_COMPRESSED = "ds-task-import-is-compressed";
    @NotNull
    private static final String ATTR_IS_ENCRYPTED = "ds-task-import-is-encrypted";
    @NotNull
    private static final String ATTR_LDIF_FILE = "ds-task-import-ldif-file";
    @NotNull
    private static final String ATTR_OVERWRITE_REJECTS = "ds-task-import-overwrite-rejects";
    @NotNull
    private static final String ATTR_REJECT_FILE = "ds-task-import-reject-file";
    @NotNull
    private static final String ATTR_REPLACE_EXISTING = "ds-task-import-replace-existing";
    @NotNull
    private static final String ATTR_SKIP_SCHEMA_VALIDATION = "ds-task-import-skip-schema-validation";
    @NotNull
    private static final String ATTR_STRIP_TRAILING_SPACES = "ds-task-import-strip-trailing-spaces";
    @NotNull
    private static final TaskProperty PROPERTY_BACKEND_ID = new TaskProperty("ds-task-import-backend-id", TaskMessages.INFO_DISPLAY_NAME_BACKEND_ID.get(), TaskMessages.INFO_DESCRIPTION_BACKEND_ID_IMPORT.get(), String.class, false, false, false);
    @NotNull
    private static final TaskProperty PROPERTY_LDIF_FILE = new TaskProperty("ds-task-import-ldif-file", TaskMessages.INFO_DISPLAY_NAME_LDIF_FILE.get(), TaskMessages.INFO_DESCRIPTION_LDIF_FILE_IMPORT.get(), String.class, true, true, false);
    @NotNull
    private static final TaskProperty PROPERTY_APPEND = new TaskProperty("ds-task-import-append", TaskMessages.INFO_DISPLAY_NAME_APPEND_TO_DB.get(), TaskMessages.INFO_DESCRIPTION_APPEND_TO_DB.get(), Boolean.class, false, false, true);
    @NotNull
    private static final TaskProperty PROPERTY_REPLACE_EXISTING = new TaskProperty("ds-task-import-replace-existing", TaskMessages.INFO_DISPLAY_NAME_REPLACE_EXISTING.get(), TaskMessages.INFO_DESCRIPTION_REPLACE_EXISTING.get(), Boolean.class, false, false, true);
    @NotNull
    private static final TaskProperty PROPERTY_REJECT_FILE = new TaskProperty("ds-task-import-reject-file", TaskMessages.INFO_DISPLAY_NAME_REJECT_FILE.get(), TaskMessages.INFO_DESCRIPTION_REJECT_FILE.get(), String.class, false, false, false);
    @NotNull
    private static final TaskProperty PROPERTY_OVERWRITE_REJECTS = new TaskProperty("ds-task-import-overwrite-rejects", TaskMessages.INFO_DISPLAY_NAME_OVERWRITE_REJECTS.get(), TaskMessages.INFO_DESCRIPTION_OVERWRITE_REJECTS.get(), Boolean.class, false, false, true);
    @NotNull
    private static final TaskProperty PROPERTY_CLEAR_BACKEND = new TaskProperty("ds-task-import-clear-backend", TaskMessages.INFO_DISPLAY_NAME_CLEAR_BACKEND.get(), TaskMessages.INFO_DESCRIPTION_CLEAR_BACKEND.get(), Boolean.class, false, false, true);
    @NotNull
    private static final TaskProperty PROPERTY_INCLUDE_BRANCH = new TaskProperty("ds-task-import-include-branch", TaskMessages.INFO_DISPLAY_NAME_INCLUDE_BRANCH.get(), TaskMessages.INFO_DESCRIPTION_INCLUDE_BRANCH_IMPORT.get(), String.class, false, true, true);
    @NotNull
    private static final TaskProperty PROPERTY_EXCLUDE_BRANCH = new TaskProperty("ds-task-import-exclude-branch", TaskMessages.INFO_DISPLAY_NAME_EXCLUDE_BRANCH.get(), TaskMessages.INFO_DESCRIPTION_EXCLUDE_BRANCH_IMPORT.get(), String.class, false, true, true);
    @NotNull
    private static final TaskProperty PROPERTY_INCLUDE_FILTER = new TaskProperty("ds-task-import-include-filter", TaskMessages.INFO_DISPLAY_NAME_INCLUDE_FILTER.get(), TaskMessages.INFO_DESCRIPTION_INCLUDE_FILTER_IMPORT.get(), String.class, false, true, true);
    @NotNull
    private static final TaskProperty PROPERTY_EXCLUDE_FILTER = new TaskProperty("ds-task-import-exclude-filter", TaskMessages.INFO_DISPLAY_NAME_EXCLUDE_FILTER.get(), TaskMessages.INFO_DESCRIPTION_EXCLUDE_FILTER_IMPORT.get(), String.class, false, true, true);
    @NotNull
    private static final TaskProperty PROPERTY_INCLUDE_ATTRIBUTE = new TaskProperty("ds-task-import-include-attribute", TaskMessages.INFO_DISPLAY_NAME_INCLUDE_ATTRIBUTE.get(), TaskMessages.INFO_DESCRIPTION_INCLUDE_ATTRIBUTE_IMPORT.get(), String.class, false, true, true);
    @NotNull
    private static final TaskProperty PROPERTY_EXCLUDE_ATTRIBUTE = new TaskProperty("ds-task-import-exclude-attribute", TaskMessages.INFO_DISPLAY_NAME_EXCLUDE_ATTRIBUTE.get(), TaskMessages.INFO_DESCRIPTION_EXCLUDE_ATTRIBUTE_IMPORT.get(), String.class, false, true, true);
    @NotNull
    private static final TaskProperty PROPERTY_IS_COMPRESSED = new TaskProperty("ds-task-import-is-compressed", TaskMessages.INFO_DISPLAY_NAME_IS_COMPRESSED_IMPORT.get(), TaskMessages.INFO_DESCRIPTION_IS_COMPRESSED_IMPORT.get(), Boolean.class, false, false, false);
    @NotNull
    private static final TaskProperty PROPERTY_IS_ENCRYPTED = new TaskProperty("ds-task-import-is-encrypted", TaskMessages.INFO_DISPLAY_NAME_IS_ENCRYPTED_IMPORT.get(), TaskMessages.INFO_DESCRIPTION_IS_ENCRYPTED_IMPORT.get(), Boolean.class, false, false, false);
    @NotNull
    private static final TaskProperty PROPERTY_ENCRYPTION_PASSPHRASE_FILE = new TaskProperty("ds-task-import-encryption-passphrase-file", TaskMessages.INFO_DISPLAY_NAME_ENCRYPTION_PASSPHRASE_FILE.get(), TaskMessages.INFO_DESCRIPTION_ENCRYPTION_PASSPHRASE_FILE.get(), String.class, false, false, true);
    @NotNull
    private static final TaskProperty PROPERTY_SKIP_SCHEMA_VALIDATION = new TaskProperty("ds-task-import-skip-schema-validation", TaskMessages.INFO_DISPLAY_NAME_SKIP_SCHEMA_VALIDATION.get(), TaskMessages.INFO_DESCRIPTION_SKIP_SCHEMA_VALIDATION.get(), Boolean.class, false, false, false);
    @NotNull
    private static final TaskProperty PROPERTY_STRIP_TRAILING_SPACES = new TaskProperty("ds-task-import-strip-trailing-spaces", TaskMessages.INFO_DISPLAY_NAME_STRIP_TRAILING_SPACES.get(), TaskMessages.INFO_DESCRIPTION_STRIP_TRAILING_SPACES.get(), Boolean.class, false, false, false);
    @NotNull
    private static final String OC_IMPORT_TASK = "ds-task-import";
    private static final long serialVersionUID = 9114913680318281750L;
    private final boolean append;
    private final boolean clearBackend;
    private final boolean isCompressed;
    private final boolean isEncrypted;
    private final boolean overwriteRejects;
    private final boolean replaceExisting;
    private final boolean skipSchemaValidation;
    private final boolean stripTrailingSpaces;
    @NotNull
    private final List<String> excludeAttributes;
    @NotNull
    private final List<String> excludeBranches;
    @NotNull
    private final List<String> excludeFilters;
    @NotNull
    private final List<String> includeAttributes;
    @NotNull
    private final List<String> includeBranches;
    @NotNull
    private final List<String> includeFilters;
    @NotNull
    private final List<String> ldifFiles;
    @Nullable
    private final String backendID;
    @Nullable
    private final String encryptionPassphraseFile;
    @Nullable
    private final String rejectFile;

    public ImportTask() {
        this.append = false;
        this.clearBackend = false;
        this.isCompressed = false;
        this.isEncrypted = false;
        this.overwriteRejects = false;
        this.replaceExisting = false;
        this.skipSchemaValidation = false;
        this.stripTrailingSpaces = false;
        this.encryptionPassphraseFile = null;
        this.excludeAttributes = null;
        this.excludeBranches = null;
        this.excludeFilters = null;
        this.includeAttributes = null;
        this.includeBranches = null;
        this.includeFilters = null;
        this.ldifFiles = null;
        this.backendID = null;
        this.rejectFile = null;
    }

    public ImportTask(@Nullable String taskID, @NotNull String backendID, @NotNull String ldifFile) {
        this(taskID, Collections.singletonList(ldifFile), backendID, false, false, null, false, true, null, null, null, null, null, null, false, false, false, null, null, null, null, null);
        Validator.ensureNotNull(ldifFile);
    }

    public ImportTask(@Nullable String taskID, @NotNull List<String> ldifFiles, @Nullable String backendID, boolean append, boolean replaceExisting, @Nullable String rejectFile, boolean overwriteRejects, boolean clearBackend, @Nullable List<String> includeBranches, @Nullable List<String> excludeBranches, @Nullable List<String> includeFilters, @Nullable List<String> excludeFilters, @Nullable List<String> includeAttributes, @Nullable List<String> excludeAttributes, boolean isCompressed, boolean isEncrypted, boolean skipSchemaValidation, @Nullable Date scheduledStartTime, @Nullable List<String> dependencyIDs, @Nullable FailedDependencyAction failedDependencyAction, @Nullable List<String> notifyOnCompletion, @Nullable List<String> notifyOnError) {
        this(taskID, ldifFiles, backendID, append, replaceExisting, rejectFile, overwriteRejects, clearBackend, includeBranches, excludeBranches, includeFilters, excludeFilters, includeAttributes, excludeAttributes, isCompressed, isEncrypted, skipSchemaValidation, false, scheduledStartTime, dependencyIDs, failedDependencyAction, notifyOnCompletion, notifyOnError);
    }

    public ImportTask(@Nullable String taskID, @NotNull List<String> ldifFiles, @Nullable String backendID, boolean append, boolean replaceExisting, @Nullable String rejectFile, boolean overwriteRejects, boolean clearBackend, @Nullable List<String> includeBranches, @Nullable List<String> excludeBranches, @Nullable List<String> includeFilters, @Nullable List<String> excludeFilters, @Nullable List<String> includeAttributes, @Nullable List<String> excludeAttributes, boolean isCompressed, boolean isEncrypted, boolean skipSchemaValidation, boolean stripTrailingSpaces, @Nullable Date scheduledStartTime, @Nullable List<String> dependencyIDs, @Nullable FailedDependencyAction failedDependencyAction, @Nullable List<String> notifyOnCompletion, @Nullable List<String> notifyOnError) {
        this(taskID, ldifFiles, backendID, append, replaceExisting, rejectFile, overwriteRejects, clearBackend, includeBranches, excludeBranches, includeFilters, excludeFilters, includeAttributes, excludeAttributes, isCompressed, isEncrypted, null, skipSchemaValidation, stripTrailingSpaces, scheduledStartTime, dependencyIDs, failedDependencyAction, notifyOnCompletion, notifyOnError);
    }

    public ImportTask(@Nullable String taskID, @NotNull List<String> ldifFiles, @Nullable String backendID, boolean append, boolean replaceExisting, @Nullable String rejectFile, boolean overwriteRejects, boolean clearBackend, @Nullable List<String> includeBranches, @Nullable List<String> excludeBranches, @Nullable List<String> includeFilters, @Nullable List<String> excludeFilters, @Nullable List<String> includeAttributes, @Nullable List<String> excludeAttributes, boolean isCompressed, boolean isEncrypted, @Nullable String encryptionPassphraseFile, boolean skipSchemaValidation, boolean stripTrailingSpaces, @Nullable Date scheduledStartTime, @Nullable List<String> dependencyIDs, @Nullable FailedDependencyAction failedDependencyAction, @Nullable List<String> notifyOnCompletion, @Nullable List<String> notifyOnError) {
        this(taskID, ldifFiles, backendID, append, replaceExisting, rejectFile, overwriteRejects, clearBackend, includeBranches, excludeBranches, includeFilters, excludeFilters, includeAttributes, excludeAttributes, isCompressed, isEncrypted, encryptionPassphraseFile, skipSchemaValidation, stripTrailingSpaces, scheduledStartTime, dependencyIDs, failedDependencyAction, null, notifyOnCompletion, null, notifyOnError, null, null, null);
    }

    public ImportTask(@Nullable String taskID, @NotNull List<String> ldifFiles, @Nullable String backendID, boolean append, boolean replaceExisting, @Nullable String rejectFile, boolean overwriteRejects, boolean clearBackend, @Nullable List<String> includeBranches, @Nullable List<String> excludeBranches, @Nullable List<String> includeFilters, @Nullable List<String> excludeFilters, @Nullable List<String> includeAttributes, @Nullable List<String> excludeAttributes, boolean isCompressed, boolean isEncrypted, @Nullable String encryptionPassphraseFile, boolean skipSchemaValidation, boolean stripTrailingSpaces, @Nullable Date scheduledStartTime, @Nullable List<String> dependencyIDs, @Nullable FailedDependencyAction failedDependencyAction, @Nullable List<String> notifyOnStart, @Nullable List<String> notifyOnCompletion, @Nullable List<String> notifyOnSuccess, @Nullable List<String> notifyOnError, @Nullable Boolean alertOnStart, @Nullable Boolean alertOnSuccess, @Nullable Boolean alertOnError) {
        super(taskID, IMPORT_TASK_CLASS, scheduledStartTime, dependencyIDs, failedDependencyAction, notifyOnStart, notifyOnCompletion, notifyOnSuccess, notifyOnError, alertOnStart, alertOnSuccess, alertOnError);
        Validator.ensureNotNull(ldifFiles);
        Validator.ensureFalse(ldifFiles.isEmpty(), "ImportTask.ldifFiles must not be empty.");
        Validator.ensureFalse(backendID == null && (includeBranches == null || includeBranches.isEmpty()));
        Validator.ensureTrue(clearBackend || append || includeBranches != null && !includeBranches.isEmpty());
        this.ldifFiles = Collections.unmodifiableList(ldifFiles);
        this.backendID = backendID;
        this.append = append;
        this.replaceExisting = replaceExisting;
        this.rejectFile = rejectFile;
        this.overwriteRejects = overwriteRejects;
        this.clearBackend = clearBackend;
        this.isCompressed = isCompressed;
        this.isEncrypted = isEncrypted;
        this.encryptionPassphraseFile = encryptionPassphraseFile;
        this.skipSchemaValidation = skipSchemaValidation;
        this.stripTrailingSpaces = stripTrailingSpaces;
        this.includeBranches = includeBranches == null ? Collections.emptyList() : Collections.unmodifiableList(includeBranches);
        this.excludeBranches = excludeBranches == null ? Collections.emptyList() : Collections.unmodifiableList(excludeBranches);
        this.includeFilters = includeFilters == null ? Collections.emptyList() : Collections.unmodifiableList(includeFilters);
        this.excludeFilters = excludeFilters == null ? Collections.emptyList() : Collections.unmodifiableList(excludeFilters);
        this.includeAttributes = includeAttributes == null ? Collections.emptyList() : Collections.unmodifiableList(includeAttributes);
        this.excludeAttributes = excludeAttributes == null ? Collections.emptyList() : Collections.unmodifiableList(excludeAttributes);
    }

    public ImportTask(@NotNull Entry entry) throws TaskException {
        super(entry);
        String[] files = entry.getAttributeValues(ATTR_LDIF_FILE);
        if (files == null || files.length == 0) {
            throw new TaskException(TaskMessages.ERR_IMPORT_TASK_NO_LDIF.get(this.getTaskEntryDN()));
        }
        this.ldifFiles = Collections.unmodifiableList(Arrays.asList(files));
        this.backendID = entry.getAttributeValue(ATTR_BACKEND_ID);
        this.append = ImportTask.parseBooleanValue(entry, ATTR_APPEND, false);
        this.replaceExisting = ImportTask.parseBooleanValue(entry, ATTR_REPLACE_EXISTING, false);
        this.rejectFile = entry.getAttributeValue(ATTR_REJECT_FILE);
        this.overwriteRejects = ImportTask.parseBooleanValue(entry, ATTR_OVERWRITE_REJECTS, false);
        this.clearBackend = ImportTask.parseBooleanValue(entry, ATTR_CLEAR_BACKEND, false);
        this.includeBranches = ImportTask.parseStringList(entry, ATTR_INCLUDE_BRANCH);
        this.excludeBranches = ImportTask.parseStringList(entry, ATTR_EXCLUDE_BRANCH);
        this.includeFilters = ImportTask.parseStringList(entry, ATTR_INCLUDE_FILTER);
        this.excludeFilters = ImportTask.parseStringList(entry, ATTR_EXCLUDE_FILTER);
        this.includeAttributes = ImportTask.parseStringList(entry, ATTR_INCLUDE_ATTRIBUTE);
        this.excludeAttributes = ImportTask.parseStringList(entry, ATTR_EXCLUDE_ATTRIBUTE);
        this.isCompressed = ImportTask.parseBooleanValue(entry, ATTR_IS_COMPRESSED, false);
        this.isEncrypted = ImportTask.parseBooleanValue(entry, ATTR_IS_ENCRYPTED, false);
        this.encryptionPassphraseFile = entry.getAttributeValue(ATTR_ENCRYPTION_PASSPHRASE_FILE);
        this.skipSchemaValidation = ImportTask.parseBooleanValue(entry, ATTR_SKIP_SCHEMA_VALIDATION, false);
        this.stripTrailingSpaces = ImportTask.parseBooleanValue(entry, ATTR_STRIP_TRAILING_SPACES, false);
    }

    public ImportTask(@NotNull Map<TaskProperty, List<Object>> properties) throws TaskException {
        super(IMPORT_TASK_CLASS, properties);
        boolean a = false;
        boolean c = false;
        boolean cB = true;
        boolean e = false;
        boolean o = false;
        boolean r = false;
        boolean ss = false;
        boolean st = false;
        String b = null;
        String pF = null;
        String rF = null;
        String[] eA = StaticUtils.NO_STRINGS;
        String[] eB = StaticUtils.NO_STRINGS;
        String[] eF = StaticUtils.NO_STRINGS;
        String[] iA = StaticUtils.NO_STRINGS;
        String[] iB = StaticUtils.NO_STRINGS;
        String[] iF = StaticUtils.NO_STRINGS;
        String[] l = StaticUtils.NO_STRINGS;
        for (Map.Entry<TaskProperty, List<Object>> entry : properties.entrySet()) {
            TaskProperty p = entry.getKey();
            String attrName = p.getAttributeName();
            List<Object> values2 = entry.getValue();
            if (attrName.equalsIgnoreCase(ATTR_BACKEND_ID)) {
                b = ImportTask.parseString(p, values2, b);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_LDIF_FILE)) {
                l = ImportTask.parseStrings(p, values2, l);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_APPEND)) {
                a = ImportTask.parseBoolean(p, values2, a);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_REPLACE_EXISTING)) {
                r = ImportTask.parseBoolean(p, values2, r);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_REJECT_FILE)) {
                rF = ImportTask.parseString(p, values2, rF);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_OVERWRITE_REJECTS)) {
                o = ImportTask.parseBoolean(p, values2, o);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_CLEAR_BACKEND)) {
                cB = ImportTask.parseBoolean(p, values2, cB);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_INCLUDE_BRANCH)) {
                iB = ImportTask.parseStrings(p, values2, iB);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_EXCLUDE_BRANCH)) {
                eB = ImportTask.parseStrings(p, values2, eB);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_INCLUDE_FILTER)) {
                iF = ImportTask.parseStrings(p, values2, iF);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_EXCLUDE_FILTER)) {
                eF = ImportTask.parseStrings(p, values2, eF);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_INCLUDE_ATTRIBUTE)) {
                iA = ImportTask.parseStrings(p, values2, iA);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_EXCLUDE_ATTRIBUTE)) {
                eA = ImportTask.parseStrings(p, values2, eA);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_IS_COMPRESSED)) {
                c = ImportTask.parseBoolean(p, values2, c);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_IS_ENCRYPTED)) {
                e = ImportTask.parseBoolean(p, values2, e);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_ENCRYPTION_PASSPHRASE_FILE)) {
                pF = ImportTask.parseString(p, values2, pF);
                continue;
            }
            if (attrName.equalsIgnoreCase(ATTR_SKIP_SCHEMA_VALIDATION)) {
                ss = ImportTask.parseBoolean(p, values2, ss);
                continue;
            }
            if (!attrName.equalsIgnoreCase(ATTR_STRIP_TRAILING_SPACES)) continue;
            st = ImportTask.parseBoolean(p, values2, st);
        }
        if (b == null && iB.length == 0) {
            throw new TaskException(TaskMessages.ERR_IMPORT_TASK_NO_BACKEND_ID_OR_INCLUDE_BRANCHES.get(this.getTaskEntryDN()));
        }
        if (l == null) {
            throw new TaskException(TaskMessages.ERR_IMPORT_TASK_NO_LDIF.get(this.getTaskEntryDN()));
        }
        this.backendID = b;
        this.ldifFiles = Collections.unmodifiableList(Arrays.asList(l));
        this.append = a;
        this.replaceExisting = r;
        this.rejectFile = rF;
        this.overwriteRejects = o;
        this.clearBackend = cB;
        this.includeAttributes = Collections.unmodifiableList(Arrays.asList(iA));
        this.excludeAttributes = Collections.unmodifiableList(Arrays.asList(eA));
        this.includeBranches = Collections.unmodifiableList(Arrays.asList(iB));
        this.excludeBranches = Collections.unmodifiableList(Arrays.asList(eB));
        this.includeFilters = Collections.unmodifiableList(Arrays.asList(iF));
        this.excludeFilters = Collections.unmodifiableList(Arrays.asList(eF));
        this.isCompressed = c;
        this.isEncrypted = e;
        this.encryptionPassphraseFile = pF;
        this.skipSchemaValidation = ss;
        this.stripTrailingSpaces = st;
    }

    @Override
    @NotNull
    public String getTaskName() {
        return TaskMessages.INFO_TASK_NAME_IMPORT.get();
    }

    @Override
    @NotNull
    public String getTaskDescription() {
        return TaskMessages.INFO_TASK_DESCRIPTION_IMPORT.get();
    }

    @NotNull
    public List<String> getLDIFFiles() {
        return this.ldifFiles;
    }

    @Nullable
    public String getBackendID() {
        return this.backendID;
    }

    public boolean append() {
        return this.append;
    }

    public boolean replaceExistingEntries() {
        return this.replaceExisting;
    }

    @Nullable
    public String getRejectFile() {
        return this.rejectFile;
    }

    public boolean overwriteRejectFile() {
        return this.overwriteRejects;
    }

    public boolean clearBackend() {
        return this.clearBackend;
    }

    @NotNull
    public List<String> getIncludeBranches() {
        return this.includeBranches;
    }

    @NotNull
    public List<String> getExcludeBranches() {
        return this.excludeBranches;
    }

    @NotNull
    public List<String> getIncludeFilters() {
        return this.includeFilters;
    }

    @NotNull
    public List<String> getExcludeFilters() {
        return this.excludeFilters;
    }

    @NotNull
    public List<String> getIncludeAttributes() {
        return this.includeAttributes;
    }

    @NotNull
    public List<String> getExcludeAttributes() {
        return this.excludeAttributes;
    }

    public boolean isCompressed() {
        return this.isCompressed;
    }

    public boolean isEncrypted() {
        return this.isEncrypted;
    }

    @NotNull
    public String getEncryptionPassphraseFile() {
        return this.encryptionPassphraseFile;
    }

    public boolean skipSchemaValidation() {
        return this.skipSchemaValidation;
    }

    public boolean stripTrailingSpaces() {
        return this.stripTrailingSpaces;
    }

    @Override
    @NotNull
    protected List<String> getAdditionalObjectClasses() {
        return Collections.singletonList(OC_IMPORT_TASK);
    }

    @Override
    @NotNull
    protected List<Attribute> getAdditionalAttributes() {
        ArrayList<Attribute> attrs = new ArrayList<Attribute>(20);
        attrs.add(new Attribute(ATTR_LDIF_FILE, this.ldifFiles));
        attrs.add(new Attribute(ATTR_APPEND, String.valueOf(this.append)));
        attrs.add(new Attribute(ATTR_REPLACE_EXISTING, String.valueOf(this.replaceExisting)));
        attrs.add(new Attribute(ATTR_OVERWRITE_REJECTS, String.valueOf(this.overwriteRejects)));
        attrs.add(new Attribute(ATTR_CLEAR_BACKEND, String.valueOf(this.clearBackend)));
        attrs.add(new Attribute(ATTR_IS_COMPRESSED, String.valueOf(this.isCompressed)));
        attrs.add(new Attribute(ATTR_IS_ENCRYPTED, String.valueOf(this.isEncrypted)));
        attrs.add(new Attribute(ATTR_SKIP_SCHEMA_VALIDATION, String.valueOf(this.skipSchemaValidation)));
        if (this.stripTrailingSpaces) {
            attrs.add(new Attribute(ATTR_STRIP_TRAILING_SPACES, String.valueOf(this.stripTrailingSpaces)));
        }
        if (this.backendID != null) {
            attrs.add(new Attribute(ATTR_BACKEND_ID, this.backendID));
        }
        if (this.rejectFile != null) {
            attrs.add(new Attribute(ATTR_REJECT_FILE, this.rejectFile));
        }
        if (!this.includeBranches.isEmpty()) {
            attrs.add(new Attribute(ATTR_INCLUDE_BRANCH, this.includeBranches));
        }
        if (!this.excludeBranches.isEmpty()) {
            attrs.add(new Attribute(ATTR_EXCLUDE_BRANCH, this.excludeBranches));
        }
        if (!this.includeAttributes.isEmpty()) {
            attrs.add(new Attribute(ATTR_INCLUDE_ATTRIBUTE, this.includeAttributes));
        }
        if (!this.excludeAttributes.isEmpty()) {
            attrs.add(new Attribute(ATTR_EXCLUDE_ATTRIBUTE, this.excludeAttributes));
        }
        if (!this.includeFilters.isEmpty()) {
            attrs.add(new Attribute(ATTR_INCLUDE_FILTER, this.includeFilters));
        }
        if (!this.excludeFilters.isEmpty()) {
            attrs.add(new Attribute(ATTR_EXCLUDE_FILTER, this.excludeFilters));
        }
        if (this.encryptionPassphraseFile != null) {
            attrs.add(new Attribute(ATTR_ENCRYPTION_PASSPHRASE_FILE, this.encryptionPassphraseFile));
        }
        return attrs;
    }

    @Override
    @NotNull
    public List<TaskProperty> getTaskSpecificProperties() {
        List<TaskProperty> propList = Arrays.asList(PROPERTY_BACKEND_ID, PROPERTY_LDIF_FILE, PROPERTY_APPEND, PROPERTY_REPLACE_EXISTING, PROPERTY_REJECT_FILE, PROPERTY_OVERWRITE_REJECTS, PROPERTY_CLEAR_BACKEND, PROPERTY_INCLUDE_BRANCH, PROPERTY_EXCLUDE_BRANCH, PROPERTY_INCLUDE_FILTER, PROPERTY_EXCLUDE_FILTER, PROPERTY_INCLUDE_ATTRIBUTE, PROPERTY_EXCLUDE_ATTRIBUTE, PROPERTY_IS_COMPRESSED, PROPERTY_IS_ENCRYPTED, PROPERTY_ENCRYPTION_PASSPHRASE_FILE, PROPERTY_SKIP_SCHEMA_VALIDATION, PROPERTY_STRIP_TRAILING_SPACES);
        return Collections.unmodifiableList(propList);
    }

    @Override
    @NotNull
    public Map<TaskProperty, List<Object>> getTaskPropertyValues() {
        LinkedHashMap<TaskProperty, List<Object>> props = new LinkedHashMap<TaskProperty, List<Object>>(StaticUtils.computeMapCapacity(20));
        if (this.backendID == null) {
            props.put(PROPERTY_BACKEND_ID, Collections.emptyList());
        } else {
            props.put(PROPERTY_BACKEND_ID, Collections.singletonList(this.backendID));
        }
        props.put(PROPERTY_LDIF_FILE, Collections.unmodifiableList(this.ldifFiles));
        props.put(PROPERTY_APPEND, Collections.singletonList(this.append));
        props.put(PROPERTY_REPLACE_EXISTING, Collections.singletonList(this.replaceExisting));
        if (this.rejectFile == null) {
            props.put(PROPERTY_REJECT_FILE, Collections.emptyList());
        } else {
            props.put(PROPERTY_REJECT_FILE, Collections.singletonList(this.rejectFile));
        }
        props.put(PROPERTY_OVERWRITE_REJECTS, Collections.singletonList(this.overwriteRejects));
        props.put(PROPERTY_CLEAR_BACKEND, Collections.singletonList(this.clearBackend));
        props.put(PROPERTY_INCLUDE_BRANCH, Collections.unmodifiableList(this.includeBranches));
        props.put(PROPERTY_EXCLUDE_BRANCH, Collections.unmodifiableList(this.excludeBranches));
        props.put(PROPERTY_INCLUDE_FILTER, Collections.unmodifiableList(this.includeFilters));
        props.put(PROPERTY_EXCLUDE_FILTER, Collections.unmodifiableList(this.excludeFilters));
        props.put(PROPERTY_INCLUDE_ATTRIBUTE, Collections.unmodifiableList(this.includeAttributes));
        props.put(PROPERTY_EXCLUDE_ATTRIBUTE, Collections.unmodifiableList(this.excludeAttributes));
        props.put(PROPERTY_IS_COMPRESSED, Collections.singletonList(this.isCompressed));
        props.put(PROPERTY_IS_ENCRYPTED, Collections.singletonList(this.isEncrypted));
        if (this.encryptionPassphraseFile == null) {
            props.put(PROPERTY_ENCRYPTION_PASSPHRASE_FILE, Collections.emptyList());
        } else {
            props.put(PROPERTY_ENCRYPTION_PASSPHRASE_FILE, Collections.singletonList(this.encryptionPassphraseFile));
        }
        props.put(PROPERTY_SKIP_SCHEMA_VALIDATION, Collections.singletonList(this.skipSchemaValidation));
        props.put(PROPERTY_STRIP_TRAILING_SPACES, Collections.singletonList(this.stripTrailingSpaces));
        props.putAll(super.getTaskPropertyValues());
        return Collections.unmodifiableMap(props);
    }
}

