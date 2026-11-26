/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds;

import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class MoveSubtreeResult
implements Serializable {
    private static final long serialVersionUID = 2881207705643180021L;
    private final boolean sourceServerAltered;
    private final boolean targetServerAltered;
    private final int entriesAddedToTarget;
    private final int entriesDeletedFromSource;
    private final int entriesReadFromSource;
    @NotNull
    private final ResultCode resultCode;
    @Nullable
    private final String adminActionRequired;
    @Nullable
    private final String errorMessage;

    MoveSubtreeResult(@NotNull ResultCode resultCode, @Nullable String errorMessage, @Nullable String adminActionRequired, boolean sourceServerAltered, boolean targetServerAltered, int entriesReadFromSource, int entriesAddedToTarget, int entriesDeletedFromSource) {
        this.resultCode = resultCode;
        this.errorMessage = errorMessage;
        this.adminActionRequired = adminActionRequired;
        this.sourceServerAltered = sourceServerAltered;
        this.targetServerAltered = targetServerAltered;
        this.entriesReadFromSource = entriesReadFromSource;
        this.entriesAddedToTarget = entriesAddedToTarget;
        this.entriesDeletedFromSource = entriesDeletedFromSource;
    }

    @NotNull
    public ResultCode getResultCode() {
        return this.resultCode;
    }

    @Nullable
    public String getErrorMessage() {
        return this.errorMessage;
    }

    @Nullable
    public String getAdminActionRequired() {
        return this.adminActionRequired;
    }

    public boolean sourceServerAltered() {
        return this.sourceServerAltered;
    }

    public boolean targetServerAltered() {
        return this.targetServerAltered;
    }

    public int getEntriesReadFromSource() {
        return this.entriesReadFromSource;
    }

    public int getEntriesAddedToTarget() {
        return this.entriesAddedToTarget;
    }

    public int getEntriesDeletedFromSource() {
        return this.entriesDeletedFromSource;
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("MoveSubtreeResult(resultCode=");
        buffer.append(this.resultCode.getName());
        if (this.errorMessage != null) {
            buffer.append(", errorMessage='");
            buffer.append(this.errorMessage);
            buffer.append('\'');
        }
        if (this.adminActionRequired != null) {
            buffer.append(", adminActionRequired='");
            buffer.append(this.adminActionRequired);
            buffer.append('\'');
        }
        buffer.append(", sourceServerAltered=");
        buffer.append(this.sourceServerAltered);
        buffer.append(", targetServerAltered=");
        buffer.append(this.targetServerAltered);
        buffer.append(", entriesReadFromSource=");
        buffer.append(this.entriesReadFromSource);
        buffer.append(", entriesAddedToTarget=");
        buffer.append(this.entriesAddedToTarget);
        buffer.append(", entriesDeletedFromSource=");
        buffer.append(this.entriesDeletedFromSource);
        buffer.append(')');
    }
}

