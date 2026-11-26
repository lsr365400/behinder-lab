/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.logs;

import com.unboundid.ldap.sdk.unboundidds.logs.AccessLogOperationType;
import com.unboundid.ldap.sdk.unboundidds.logs.LogException;
import com.unboundid.ldap.sdk.unboundidds.logs.LogMessage;
import com.unboundid.ldap.sdk.unboundidds.logs.OperationRequestAccessLogMessage;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotExtensible
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public class ModifyDNRequestAccessLogMessage
extends OperationRequestAccessLogMessage {
    private static final long serialVersionUID = -1968625384801993253L;
    @Nullable
    private final Boolean deleteOldRDN;
    @Nullable
    private final String dn = this.getNamedValue("dn");
    @Nullable
    private final String newRDN = this.getNamedValue("newRDN");
    @Nullable
    private final String newSuperiorDN;

    public ModifyDNRequestAccessLogMessage(@NotNull String s) throws LogException {
        this(new LogMessage(s));
    }

    public ModifyDNRequestAccessLogMessage(@NotNull LogMessage m) {
        super(m);
        this.deleteOldRDN = this.getNamedValueAsBoolean("deleteOldRDN");
        this.newSuperiorDN = this.getNamedValue("newSuperior");
    }

    @Nullable
    public final String getDN() {
        return this.dn;
    }

    @Nullable
    public final String getNewRDN() {
        return this.newRDN;
    }

    @Nullable
    public final Boolean deleteOldRDN() {
        return this.deleteOldRDN;
    }

    @Nullable
    public final String getNewSuperiorDN() {
        return this.newSuperiorDN;
    }

    @Override
    @NotNull
    public final AccessLogOperationType getOperationType() {
        return AccessLogOperationType.MODDN;
    }
}

