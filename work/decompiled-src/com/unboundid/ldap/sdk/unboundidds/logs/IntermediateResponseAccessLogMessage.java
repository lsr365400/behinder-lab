/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.logs;

import com.unboundid.ldap.sdk.unboundidds.logs.AccessLogMessageType;
import com.unboundid.ldap.sdk.unboundidds.logs.AccessLogOperationType;
import com.unboundid.ldap.sdk.unboundidds.logs.LogException;
import com.unboundid.ldap.sdk.unboundidds.logs.LogMessage;
import com.unboundid.ldap.sdk.unboundidds.logs.OperationRequestAccessLogMessage;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.StringTokenizer;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class IntermediateResponseAccessLogMessage
extends OperationRequestAccessLogMessage {
    private static final long serialVersionUID = 4480365381503945078L;
    @NotNull
    private final AccessLogOperationType operationType;
    @NotNull
    private final List<String> responseControlOIDs;
    @Nullable
    private final String name;
    @Nullable
    private final String oid = this.getNamedValue("oid");
    @Nullable
    private final String value;

    public IntermediateResponseAccessLogMessage(@NotNull String s) throws LogException {
        this(new LogMessage(s));
    }

    public IntermediateResponseAccessLogMessage(@NotNull LogMessage m) {
        super(m);
        this.name = this.getNamedValue("name");
        this.value = this.getNamedValue("value");
        String controlStr = this.getNamedValue("responseControls");
        if (controlStr == null) {
            this.responseControlOIDs = Collections.emptyList();
        } else {
            LinkedList<String> controlList = new LinkedList<String>();
            StringTokenizer t2 = new StringTokenizer(controlStr, ",");
            while (t2.hasMoreTokens()) {
                controlList.add(t2.nextToken());
            }
            this.responseControlOIDs = Collections.unmodifiableList(controlList);
        }
        this.operationType = m.hasUnnamedValue(AccessLogOperationType.ADD.getLogIdentifier()) ? AccessLogOperationType.ADD : (m.hasUnnamedValue(AccessLogOperationType.BIND.getLogIdentifier()) ? AccessLogOperationType.BIND : (m.hasUnnamedValue(AccessLogOperationType.COMPARE.getLogIdentifier()) ? AccessLogOperationType.COMPARE : (m.hasUnnamedValue(AccessLogOperationType.DELETE.getLogIdentifier()) ? AccessLogOperationType.DELETE : (m.hasUnnamedValue(AccessLogOperationType.EXTENDED.getLogIdentifier()) ? AccessLogOperationType.EXTENDED : (m.hasUnnamedValue(AccessLogOperationType.MODIFY.getLogIdentifier()) ? AccessLogOperationType.MODIFY : (m.hasUnnamedValue(AccessLogOperationType.MODDN.getLogIdentifier()) ? AccessLogOperationType.MODDN : (m.hasUnnamedValue(AccessLogOperationType.SEARCH.getLogIdentifier()) ? AccessLogOperationType.SEARCH : AccessLogOperationType.EXTENDED)))))));
    }

    @Nullable
    public String getOID() {
        return this.oid;
    }

    @Nullable
    public String getIntermediateResponseName() {
        return this.name;
    }

    @Nullable
    public String getValueString() {
        return this.value;
    }

    @NotNull
    public List<String> getResponseControlOIDs() {
        return this.responseControlOIDs;
    }

    @Override
    @NotNull
    public AccessLogMessageType getMessageType() {
        return AccessLogMessageType.INTERMEDIATE_RESPONSE;
    }

    @Override
    @NotNull
    public AccessLogOperationType getOperationType() {
        return this.operationType;
    }
}

