/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.protocol;

import com.unboundid.asn1.ASN1Buffer;
import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Integer;
import com.unboundid.asn1.ASN1StreamReader;
import com.unboundid.ldap.protocol.ProtocolMessages;
import com.unboundid.ldap.protocol.ProtocolOp;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.util.Debug;
import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@InternalUseOnly
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class AbandonRequestProtocolOp
implements ProtocolOp {
    private static final long serialVersionUID = -7824390696388231825L;
    private final int idToAbandon;

    public AbandonRequestProtocolOp(int idToAbandon) {
        this.idToAbandon = idToAbandon;
    }

    AbandonRequestProtocolOp(@NotNull ASN1StreamReader reader) throws LDAPException {
        try {
            this.idToAbandon = reader.readInteger();
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ProtocolMessages.ERR_ABANDON_REQUEST_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    public int getIDToAbandon() {
        return this.idToAbandon;
    }

    @Override
    public byte getProtocolOpType() {
        return 80;
    }

    @Override
    @NotNull
    public ASN1Element encodeProtocolOp() {
        return new ASN1Integer(80, this.idToAbandon);
    }

    @NotNull
    public static AbandonRequestProtocolOp decodeProtocolOp(@NotNull ASN1Element element) throws LDAPException {
        try {
            return new AbandonRequestProtocolOp(ASN1Integer.decodeAsInteger(element).intValue());
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ProtocolMessages.ERR_ABANDON_REQUEST_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @Override
    public void writeTo(@NotNull ASN1Buffer buffer) {
        buffer.addInteger((byte)80, this.idToAbandon);
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("AbandonRequestProtocolOp(idToAbandon=");
        buffer.append(this.idToAbandon);
        buffer.append(')');
    }
}

