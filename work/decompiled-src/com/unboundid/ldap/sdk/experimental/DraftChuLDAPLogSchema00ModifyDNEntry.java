/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.experimental;

import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ModifyDNRequest;
import com.unboundid.ldap.sdk.OperationType;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.experimental.DraftChuLDAPLogSchema00Entry;
import com.unboundid.ldap.sdk.experimental.ExperimentalMessages;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class DraftChuLDAPLogSchema00ModifyDNEntry
extends DraftChuLDAPLogSchema00Entry {
    @NotNull
    public static final String ATTR_DELETE_OLD_RDN = "reqDeleteOldRDN";
    @NotNull
    public static final String ATTR_NEW_RDN = "reqNewRDN";
    @NotNull
    public static final String ATTR_NEW_SUPERIOR_DN = "reqNewSuperior";
    private static final long serialVersionUID = 5891004379538957384L;
    private final boolean deleteOldRDN;
    @NotNull
    private final String newRDN;
    @Nullable
    private final String newSuperiorDN;

    public DraftChuLDAPLogSchema00ModifyDNEntry(@NotNull Entry entry) throws LDAPException {
        super(entry, OperationType.MODIFY_DN);
        this.newRDN = entry.getAttributeValue(ATTR_NEW_RDN);
        if (this.newRDN == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_LOGSCHEMA_DECODE_MISSING_REQUIRED_ATTR.get(entry.getDN(), ATTR_NEW_RDN));
        }
        String deleteOldRDNString = entry.getAttributeValue(ATTR_DELETE_OLD_RDN);
        if (deleteOldRDNString == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_LOGSCHEMA_DECODE_MISSING_REQUIRED_ATTR.get(entry.getDN(), ATTR_DELETE_OLD_RDN));
        }
        String lowerDeleteOldRDN = StaticUtils.toLowerCase(deleteOldRDNString);
        if (lowerDeleteOldRDN.equals("true")) {
            this.deleteOldRDN = true;
        } else if (lowerDeleteOldRDN.equals("false")) {
            this.deleteOldRDN = false;
        } else {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_LOGSCHEMA_DECODE_MODIFY_DN_DELETE_OLD_RDN_ERROR.get(entry.getDN(), ATTR_DELETE_OLD_RDN, deleteOldRDNString));
        }
        this.newSuperiorDN = entry.getAttributeValue(ATTR_NEW_SUPERIOR_DN);
    }

    @NotNull
    public String getNewRDN() {
        return this.newRDN;
    }

    public boolean deleteOldRDN() {
        return this.deleteOldRDN;
    }

    @Nullable
    public String getNewSuperiorDN() {
        return this.newSuperiorDN;
    }

    @NotNull
    public ModifyDNRequest toModifyDNRequest() {
        return new ModifyDNRequest(this.getTargetEntryDN(), this.newRDN, this.deleteOldRDN, this.newSuperiorDN, this.getRequestControlArray());
    }
}

