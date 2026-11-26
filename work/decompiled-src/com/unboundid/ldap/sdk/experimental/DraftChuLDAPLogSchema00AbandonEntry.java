/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.experimental;

import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.OperationType;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.experimental.DraftChuLDAPLogSchema00Entry;
import com.unboundid.ldap.sdk.experimental.ExperimentalMessages;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class DraftChuLDAPLogSchema00AbandonEntry
extends DraftChuLDAPLogSchema00Entry {
    @NotNull
    public static final String ATTR_ID_TO_ABANDON = "reqId";
    private static final long serialVersionUID = -5205545654036097510L;
    private final int idToAbandon;

    public DraftChuLDAPLogSchema00AbandonEntry(@NotNull Entry entry) throws LDAPException {
        super(entry, OperationType.ABANDON);
        String idString = entry.getAttributeValue(ATTR_ID_TO_ABANDON);
        if (idString == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_LOGSCHEMA_DECODE_MISSING_REQUIRED_ATTR.get(entry.getDN(), ATTR_ID_TO_ABANDON));
        }
        try {
            this.idToAbandon = Integer.parseInt(idString);
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_LOGSCHEMA_DECODE_ABANDON_ID_ERROR.get(entry.getDN(), ATTR_ID_TO_ABANDON, idString), e);
        }
    }

    public int getIDToAbandon() {
        return this.idToAbandon;
    }
}

