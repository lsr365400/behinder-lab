/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.protocol;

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
import com.unboundid.ldap.sdk.Modification;
import com.unboundid.ldap.sdk.ModifyRequest;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.util.Debug;
import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

@InternalUseOnly
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ModifyRequestProtocolOp
implements ProtocolOp {
    private static final long serialVersionUID = -6294739625253826184L;
    @NotNull
    private final List<Modification> modifications;
    @NotNull
    private final String dn;

    public ModifyRequestProtocolOp(@NotNull String dn, @NotNull List<Modification> modifications) {
        this.dn = dn;
        this.modifications = Collections.unmodifiableList(modifications);
    }

    public ModifyRequestProtocolOp(@NotNull ModifyRequest request) {
        this.dn = request.getDN();
        this.modifications = request.getModifications();
    }

    ModifyRequestProtocolOp(@NotNull ASN1StreamReader reader) throws LDAPException {
        try {
            reader.beginSequence();
            this.dn = reader.readString();
            Validator.ensureNotNull(this.dn);
            ArrayList<Modification> mods = new ArrayList<Modification>(5);
            ASN1StreamReaderSequence modSequence = reader.beginSequence();
            while (modSequence.hasMoreElements()) {
                mods.add(Modification.readFrom(reader));
            }
            this.modifications = Collections.unmodifiableList(mods);
        } catch (LDAPException le) {
            Debug.debugException(le);
            throw le;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ProtocolMessages.ERR_MODIFY_REQUEST_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    public String getDN() {
        return this.dn;
    }

    @NotNull
    public List<Modification> getModifications() {
        return this.modifications;
    }

    @Override
    public byte getProtocolOpType() {
        return 102;
    }

    @Override
    @NotNull
    public ASN1Element encodeProtocolOp() {
        ArrayList<ASN1Sequence> modElements = new ArrayList<ASN1Sequence>(this.modifications.size());
        for (Modification m : this.modifications) {
            modElements.add(m.encode());
        }
        return new ASN1Sequence(102, new ASN1OctetString(this.dn), new ASN1Sequence(modElements));
    }

    @NotNull
    public static ModifyRequestProtocolOp decodeProtocolOp(@NotNull ASN1Element element) throws LDAPException {
        try {
            ASN1Element[] elements = ASN1Sequence.decodeAsSequence(element).elements();
            String dn = ASN1OctetString.decodeAsOctetString(elements[0]).stringValue();
            ASN1Element[] modElements = ASN1Sequence.decodeAsSequence(elements[1]).elements();
            ArrayList<Modification> mods = new ArrayList<Modification>(modElements.length);
            for (ASN1Element e : modElements) {
                mods.add(Modification.decode(ASN1Sequence.decodeAsSequence(e)));
            }
            return new ModifyRequestProtocolOp(dn, mods);
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ProtocolMessages.ERR_MODIFY_REQUEST_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @Override
    public void writeTo(@NotNull ASN1Buffer writer) {
        ASN1BufferSequence opSequence = writer.beginSequence((byte)102);
        writer.addOctetString(this.dn);
        ASN1BufferSequence modSequence = writer.beginSequence();
        for (Modification m : this.modifications) {
            m.writeTo(writer);
        }
        modSequence.end();
        opSequence.end();
    }

    @NotNull
    public ModifyRequest toModifyRequest(@Nullable Control ... controls) {
        return new ModifyRequest(this.dn, this.modifications, controls);
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("ModifyRequestProtocolOp(dn='");
        buffer.append(this.dn);
        buffer.append("', mods={");
        Iterator<Modification> iterator2 = this.modifications.iterator();
        while (iterator2.hasNext()) {
            iterator2.next().toString(buffer);
            if (!iterator2.hasNext()) continue;
            buffer.append(',');
        }
        buffer.append("})");
    }
}

