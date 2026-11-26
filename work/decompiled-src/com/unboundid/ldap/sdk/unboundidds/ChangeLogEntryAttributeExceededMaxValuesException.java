/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds;

import com.unboundid.ldap.sdk.unboundidds.ChangeLogEntryAttributeExceededMaxValuesCount;
import com.unboundid.util.LDAPSDKException;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ChangeLogEntryAttributeExceededMaxValuesException
extends LDAPSDKException {
    private static final long serialVersionUID = -9108989779921909512L;
    @NotNull
    private final ChangeLogEntryAttributeExceededMaxValuesCount attrInfo;

    public ChangeLogEntryAttributeExceededMaxValuesException(@NotNull String message, @NotNull ChangeLogEntryAttributeExceededMaxValuesCount attrInfo) {
        super(message);
        this.attrInfo = attrInfo;
    }

    @NotNull
    public ChangeLogEntryAttributeExceededMaxValuesCount getAttributeInfo() {
        return this.attrInfo;
    }
}

