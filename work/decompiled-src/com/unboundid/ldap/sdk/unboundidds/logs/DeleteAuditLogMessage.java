/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.logs;

import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.ChangeType;
import com.unboundid.ldap.sdk.ReadOnlyEntry;
import com.unboundid.ldap.sdk.unboundidds.controls.UndeleteRequestControl;
import com.unboundid.ldap.sdk.unboundidds.logs.AuditLogException;
import com.unboundid.ldap.sdk.unboundidds.logs.AuditLogMessage;
import com.unboundid.ldap.sdk.unboundidds.logs.LogMessages;
import com.unboundid.ldif.LDIFAddChangeRecord;
import com.unboundid.ldif.LDIFChangeRecord;
import com.unboundid.ldif.LDIFDeleteChangeRecord;
import com.unboundid.ldif.LDIFException;
import com.unboundid.ldif.LDIFReader;
import com.unboundid.util.Debug;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class DeleteAuditLogMessage
extends AuditLogMessage {
    private static final long serialVersionUID = 2082830761413726711L;
    @Nullable
    private final Boolean deletedAsPartOfSubtreeDelete;
    @Nullable
    private final Boolean isSubtreeDelete;
    @Nullable
    private final Boolean isSoftDelete;
    @Nullable
    private final Boolean isSoftDeletedEntry;
    @NotNull
    private final LDIFDeleteChangeRecord deleteChangeRecord;
    @Nullable
    private final List<Attribute> deletedEntryVirtualAttributes;
    @Nullable
    private final ReadOnlyEntry deletedEntry;
    @Nullable
    private final String softDeletedEntryDN;

    public DeleteAuditLogMessage(@NotNull String ... logMessageLines) throws AuditLogException {
        this(StaticUtils.toList(logMessageLines), logMessageLines);
    }

    public DeleteAuditLogMessage(@NotNull List<String> logMessageLines) throws AuditLogException {
        this(logMessageLines, StaticUtils.toArray(logMessageLines, String.class));
    }

    private DeleteAuditLogMessage(@NotNull List<String> logMessageLineList, @NotNull String[] logMessageLineArray) throws AuditLogException {
        super(logMessageLineList);
        try {
            LDIFChangeRecord changeRecord = LDIFReader.decodeChangeRecord(logMessageLineArray);
            if (!(changeRecord instanceof LDIFDeleteChangeRecord)) {
                throw new AuditLogException(logMessageLineList, LogMessages.ERR_DELETE_AUDIT_LOG_MESSAGE_CHANGE_TYPE_NOT_DELETE.get(changeRecord.getChangeType().getName(), ChangeType.DELETE.getName()));
            }
            this.deleteChangeRecord = (LDIFDeleteChangeRecord)changeRecord;
        } catch (LDIFException e) {
            Debug.debugException(e);
            throw new AuditLogException(logMessageLineList, LogMessages.ERR_DELETE_AUDIT_LOG_MESSAGE_LINES_NOT_CHANGE_RECORD.get(StaticUtils.getExceptionMessage(e)), e);
        }
        this.deletedAsPartOfSubtreeDelete = DeleteAuditLogMessage.getNamedValueAsBoolean("deletedAsPartOfSubtreeDelete", this.getHeaderNamedValues());
        this.isSubtreeDelete = DeleteAuditLogMessage.getNamedValueAsBoolean("isSubtreeDelete", this.getHeaderNamedValues());
        this.isSoftDelete = DeleteAuditLogMessage.getNamedValueAsBoolean("isSoftDelete", this.getHeaderNamedValues());
        this.isSoftDeletedEntry = DeleteAuditLogMessage.getNamedValueAsBoolean("isSoftDeletedEntry", this.getHeaderNamedValues());
        this.softDeletedEntryDN = this.getHeaderNamedValues().get("softDeletedEntryDN");
        this.deletedEntry = DeleteAuditLogMessage.decodeCommentedEntry("Deleted entry real attributes", logMessageLineList, this.deleteChangeRecord.getDN());
        ReadOnlyEntry virtualAttributeEntry = DeleteAuditLogMessage.decodeCommentedEntry("Deleted entry virtual attributes", logMessageLineList, this.deleteChangeRecord.getDN());
        this.deletedEntryVirtualAttributes = virtualAttributeEntry == null ? null : Collections.unmodifiableList(new ArrayList<Attribute>(virtualAttributeEntry.getAttributes()));
    }

    DeleteAuditLogMessage(@NotNull List<String> logMessageLines, @NotNull LDIFDeleteChangeRecord deleteChangeRecord) throws AuditLogException {
        super(logMessageLines);
        this.deleteChangeRecord = deleteChangeRecord;
        this.deletedAsPartOfSubtreeDelete = DeleteAuditLogMessage.getNamedValueAsBoolean("deletedAsPartOfSubtreeDelete", this.getHeaderNamedValues());
        this.isSubtreeDelete = DeleteAuditLogMessage.getNamedValueAsBoolean("isSubtreeDelete", this.getHeaderNamedValues());
        this.isSoftDelete = DeleteAuditLogMessage.getNamedValueAsBoolean("isSoftDelete", this.getHeaderNamedValues());
        this.isSoftDeletedEntry = DeleteAuditLogMessage.getNamedValueAsBoolean("isSoftDeletedEntry", this.getHeaderNamedValues());
        this.softDeletedEntryDN = this.getHeaderNamedValues().get("softDeletedEntryDN");
        this.deletedEntry = DeleteAuditLogMessage.decodeCommentedEntry("Deleted entry real attributes", logMessageLines, deleteChangeRecord.getDN());
        ReadOnlyEntry virtualAttributeEntry = DeleteAuditLogMessage.decodeCommentedEntry("Deleted entry virtual attributes", logMessageLines, deleteChangeRecord.getDN());
        this.deletedEntryVirtualAttributes = virtualAttributeEntry == null ? null : Collections.unmodifiableList(new ArrayList<Attribute>(virtualAttributeEntry.getAttributes()));
    }

    @Override
    @NotNull
    public String getDN() {
        return this.deleteChangeRecord.getDN();
    }

    @Nullable
    public Boolean getIsSubtreeDelete() {
        return this.isSubtreeDelete;
    }

    @Nullable
    public Boolean getDeletedAsPartOfSubtreeDelete() {
        return this.deletedAsPartOfSubtreeDelete;
    }

    @Nullable
    public Boolean getIsSoftDelete() {
        return this.isSoftDelete;
    }

    @Nullable
    public String getSoftDeletedEntryDN() {
        return this.softDeletedEntryDN;
    }

    @Nullable
    public Boolean getIsSoftDeletedEntry() {
        return this.isSoftDeletedEntry;
    }

    @Nullable
    public ReadOnlyEntry getDeletedEntry() {
        return this.deletedEntry;
    }

    @Nullable
    public List<Attribute> getDeletedEntryVirtualAttributes() {
        return this.deletedEntryVirtualAttributes;
    }

    @Override
    @NotNull
    public ChangeType getChangeType() {
        return ChangeType.DELETE;
    }

    @Override
    @NotNull
    public LDIFDeleteChangeRecord getChangeRecord() {
        return this.deleteChangeRecord;
    }

    @Override
    public boolean isRevertible() {
        if (this.isSubtreeDelete != null && this.isSubtreeDelete.booleanValue()) {
            return false;
        }
        if (this.isSoftDelete != null && this.isSoftDelete.booleanValue()) {
            return this.softDeletedEntryDN != null;
        }
        return this.deletedEntry != null;
    }

    @Override
    @NotNull
    public List<LDIFChangeRecord> getRevertChangeRecords() throws AuditLogException {
        if (this.isSubtreeDelete != null && this.isSubtreeDelete.booleanValue()) {
            if (this.deletedEntry == null) {
                throw new AuditLogException(this.getLogMessageLines(), LogMessages.ERR_DELETE_AUDIT_LOG_MESSAGE_SUBTREE_DELETE_WITHOUT_ENTRY.get(this.deleteChangeRecord.getDN()));
            }
            throw new AuditLogException(this.getLogMessageLines(), LogMessages.ERR_DELETE_AUDIT_LOG_MESSAGE_SUBTREE_DELETE_WITH_ENTRY.get(this.deleteChangeRecord.getDN()));
        }
        if (this.isSoftDelete != null && this.isSoftDelete.booleanValue()) {
            if (this.softDeletedEntryDN != null) {
                return Collections.singletonList(new LDIFAddChangeRecord(UndeleteRequestControl.createUndeleteRequest(this.deleteChangeRecord.getDN(), this.softDeletedEntryDN)));
            }
            throw new AuditLogException(this.getLogMessageLines(), LogMessages.ERR_DELETE_AUDIT_LOG_MESSAGE_NO_SOFT_DELETED_ENTRY_DN.get(this.deleteChangeRecord.getDN()));
        }
        if (this.deletedEntry != null) {
            return Collections.singletonList(new LDIFAddChangeRecord(this.deletedEntry));
        }
        throw new AuditLogException(this.getLogMessageLines(), LogMessages.ERR_DELETE_AUDIT_LOG_MESSAGE_DELETED_ENTRY.get(this.deleteChangeRecord.getDN()));
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append(this.getUncommentedHeaderLine());
        buffer.append("; changeType=delete; dn=\"");
        buffer.append(this.deleteChangeRecord.getDN());
        buffer.append('\"');
    }
}

