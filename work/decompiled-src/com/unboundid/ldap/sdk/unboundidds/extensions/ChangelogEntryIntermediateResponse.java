/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.ChangeLogEntry;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.IntermediateResponse;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPRuntimeException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.UnboundIDChangeLogEntry;
import com.unboundid.ldap.sdk.unboundidds.extensions.ExtOpMessages;
import com.unboundid.util.Base64;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;
import java.util.Collection;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ChangelogEntryIntermediateResponse
extends IntermediateResponse {
    @NotNull
    public static final String CHANGELOG_ENTRY_INTERMEDIATE_RESPONSE_OID = "1.3.6.1.4.1.30221.2.6.11";
    private static final long serialVersionUID = 5616371094806687752L;
    @NotNull
    private final ASN1OctetString resumeToken;
    @NotNull
    private final UnboundIDChangeLogEntry changeLogEntry;
    @NotNull
    private final String serverID;

    public ChangelogEntryIntermediateResponse(@NotNull ChangeLogEntry changeLogEntry, @NotNull String serverID, @NotNull ASN1OctetString resumeToken, @Nullable Control ... controls) {
        super(CHANGELOG_ENTRY_INTERMEDIATE_RESPONSE_OID, ChangelogEntryIntermediateResponse.encodeValue(changeLogEntry, serverID, resumeToken), controls);
        if (changeLogEntry instanceof UnboundIDChangeLogEntry) {
            this.changeLogEntry = (UnboundIDChangeLogEntry)changeLogEntry;
        } else {
            try {
                this.changeLogEntry = new UnboundIDChangeLogEntry(changeLogEntry);
            } catch (LDAPException le) {
                Debug.debugException(le);
                throw new LDAPRuntimeException(le);
            }
        }
        this.serverID = serverID;
        this.resumeToken = resumeToken;
    }

    public ChangelogEntryIntermediateResponse(@NotNull IntermediateResponse r) throws LDAPException {
        super(r);
        ASN1Sequence valueSequence;
        ASN1OctetString value = r.getValue();
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_CHANGELOG_ENTRY_IR_NO_VALUE.get());
        }
        try {
            valueSequence = ASN1Sequence.decodeAsSequence(value.getValue());
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_CHANGELOG_ENTRY_IR_VALUE_NOT_SEQUENCE.get(StaticUtils.getExceptionMessage(e)), e);
        }
        ASN1Element[] valueElements = valueSequence.elements();
        if (valueElements.length != 4) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_CHANGELOG_ENTRY_IR_INVALID_VALUE_COUNT.get(valueElements.length));
        }
        this.resumeToken = ASN1OctetString.decodeAsOctetString(valueElements[0]);
        this.serverID = ASN1OctetString.decodeAsOctetString(valueElements[1]).stringValue();
        String dn = ASN1OctetString.decodeAsOctetString(valueElements[2]).stringValue();
        try {
            ASN1Element[] attrsElements = ASN1Sequence.decodeAsSequence(valueElements[3]).elements();
            ArrayList<Attribute> attributes = new ArrayList<Attribute>(attrsElements.length);
            for (ASN1Element e : attrsElements) {
                attributes.add(Attribute.decode(ASN1Sequence.decodeAsSequence(e)));
            }
            this.changeLogEntry = new UnboundIDChangeLogEntry(new Entry(dn, attributes));
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_CHANGELOG_ENTRY_IR_ERROR_PARSING_VALUE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    private static ASN1OctetString encodeValue(@NotNull ChangeLogEntry changeLogEntry, @NotNull String serverID, @NotNull ASN1OctetString resumeToken) {
        Validator.ensureNotNull(changeLogEntry);
        Validator.ensureNotNull(serverID);
        Validator.ensureNotNull(resumeToken);
        Collection<Attribute> attrs = changeLogEntry.getAttributes();
        ArrayList<ASN1Sequence> attrElements = new ArrayList<ASN1Sequence>(attrs.size());
        for (Attribute a : attrs) {
            attrElements.add(a.encode());
        }
        ASN1Sequence s = new ASN1Sequence(resumeToken, new ASN1OctetString(serverID), new ASN1OctetString(changeLogEntry.getDN()), new ASN1Sequence(attrElements));
        return new ASN1OctetString(s.encode());
    }

    @NotNull
    public UnboundIDChangeLogEntry getChangeLogEntry() {
        return this.changeLogEntry;
    }

    @NotNull
    public String getServerID() {
        return this.serverID;
    }

    @NotNull
    public ASN1OctetString getResumeToken() {
        return this.resumeToken;
    }

    @Override
    @NotNull
    public String getIntermediateResponseName() {
        return ExtOpMessages.INFO_CHANGELOG_ENTRY_IR_NAME.get();
    }

    @Override
    @NotNull
    public String valueToString() {
        StringBuilder buffer = new StringBuilder();
        buffer.append("changeNumber='");
        buffer.append(this.changeLogEntry.getChangeNumber());
        buffer.append("' changeType='");
        buffer.append(this.changeLogEntry.getChangeType().getName());
        buffer.append("' targetDN='");
        buffer.append(this.changeLogEntry.getTargetDN());
        buffer.append("' serverID='");
        buffer.append(this.serverID);
        buffer.append("' resumeToken='");
        Base64.encode(this.resumeToken.getValue(), buffer);
        buffer.append('\'');
        return buffer.toString();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("ChangelogEntryIntermediateResponse(");
        int messageID = this.getMessageID();
        if (messageID >= 0) {
            buffer.append("messageID=");
            buffer.append(messageID);
            buffer.append(", ");
        }
        buffer.append("changelogEntry=");
        this.changeLogEntry.toString(buffer);
        buffer.append(", serverID='");
        buffer.append(this.serverID);
        buffer.append("', resumeToken='");
        Base64.encode(this.resumeToken.getValue(), buffer);
        buffer.append('\'');
        Control[] controls = this.getControls();
        if (controls.length > 0) {
            buffer.append(", controls={");
            for (int i = 0; i < controls.length; ++i) {
                if (i > 0) {
                    buffer.append(", ");
                }
                buffer.append(controls[i]);
            }
            buffer.append('}');
        }
        buffer.append(')');
    }
}

