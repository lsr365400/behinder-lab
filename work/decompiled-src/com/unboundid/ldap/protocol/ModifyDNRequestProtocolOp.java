/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.protocol;

import com.unboundid.asn1.ASN1Boolean;
import com.unboundid.asn1.ASN1Buffer;
import com.unboundid.asn1.ASN1BufferSequence;
import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.asn1.ASN1StreamReader;
import com.unboundid.asn1.ASN1StreamReaderSequence;
import com.unboundid.ldap.protocol.ProtocolMessages;
import com.unboundid.ldap.protocol.ProtocolOp;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ModifyDNRequest;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.util.Debug;
import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@InternalUseOnly
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ModifyDNRequestProtocolOp
implements ProtocolOp {
    public static final byte TYPE_NEW_SUPERIOR = -128;
    private static final long serialVersionUID = 7514385089303489375L;
    private final boolean deleteOldRDN;
    @NotNull
    private final String dn;
    @NotNull
    private final String newRDN;
    @Nullable
    private final String newSuperiorDN;

    public ModifyDNRequestProtocolOp(@NotNull String dn, @NotNull String newRDN, boolean deleteOldRDN, @Nullable String newSuperiorDN) {
        this.dn = dn;
        this.newRDN = newRDN;
        this.deleteOldRDN = deleteOldRDN;
        this.newSuperiorDN = newSuperiorDN;
    }

    public ModifyDNRequestProtocolOp(@NotNull ModifyDNRequest request) {
        this.dn = request.getDN();
        this.newRDN = request.getNewRDN();
        this.deleteOldRDN = request.deleteOldRDN();
        this.newSuperiorDN = request.getNewSuperiorDN();
    }

    ModifyDNRequestProtocolOp(@NotNull ASN1StreamReader reader) throws LDAPException {
        try {
            ASN1StreamReaderSequence opSequence = reader.beginSequence();
            this.dn = reader.readString();
            this.newRDN = reader.readString();
            this.deleteOldRDN = reader.readBoolean();
            this.newSuperiorDN = opSequence.hasMoreElements() ? reader.readString() : null;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ProtocolMessages.ERR_MODIFY_DN_REQUEST_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    public String getDN() {
        return this.dn;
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

    @Override
    public byte getProtocolOpType() {
        return 108;
    }

    @Override
    @NotNull
    public ASN1Element encodeProtocolOp() {
        if (this.newSuperiorDN == null) {
            return new ASN1Sequence(108, new ASN1OctetString(this.dn), new ASN1OctetString(this.newRDN), new ASN1Boolean(this.deleteOldRDN));
        }
        return new ASN1Sequence(108, new ASN1OctetString(this.dn), new ASN1OctetString(this.newRDN), new ASN1Boolean(this.deleteOldRDN), new ASN1OctetString(-128, this.newSuperiorDN));
    }

    @NotNull
    public static ModifyDNRequestProtocolOp decodeProtocolOp(@NotNull ASN1Element element) throws LDAPException {
        try {
            ASN1Element[] elements = ASN1Sequence.decodeAsSequence(element).elements();
            String dn = ASN1OctetString.decodeAsOctetString(elements[0]).stringValue();
            String newRDN = ASN1OctetString.decodeAsOctetString(elements[1]).stringValue();
            boolean deleteOldRDN = ASN1Boolean.decodeAsBoolean(elements[2]).booleanValue();
            String newSuperiorDN = elements.length > 3 ? ASN1OctetString.decodeAsOctetString(elements[3]).stringValue() : null;
            return new ModifyDNRequestProtocolOp(dn, newRDN, deleteOldRDN, newSuperiorDN);
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ProtocolMessages.ERR_MODIFY_DN_REQUEST_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @Override
    public void writeTo(@NotNull ASN1Buffer buffer) {
        ASN1BufferSequence opSequence = buffer.beginSequence((byte)108);
        buffer.addOctetString(this.dn);
        buffer.addOctetString(this.newRDN);
        buffer.addBoolean(this.deleteOldRDN);
        if (this.newSuperiorDN != null) {
            buffer.addOctetString((byte)-128, this.newSuperiorDN);
        }
        opSequence.end();
    }

    @NotNull
    public ModifyDNRequest toModifyDNRequest(@Nullable Control ... controls) {
        return new ModifyDNRequest(this.dn, this.newRDN, this.deleteOldRDN, this.newSuperiorDN, controls);
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("ModifyDNRequestProtocolOp(dn='");
        buffer.append(this.dn);
        buffer.append("', newRDN='");
        buffer.append(this.newRDN);
        buffer.append("', deleteOldRDN=");
        buffer.append(this.deleteOldRDN);
        if (this.newSuperiorDN != null) {
            buffer.append(", newSuperiorDN='");
            buffer.append(this.newSuperiorDN);
            buffer.append('\'');
        }
        buffer.append(')');
    }
}

