/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.protocol;

import com.unboundid.asn1.ASN1Buffer;
import com.unboundid.asn1.ASN1BufferSequence;
import com.unboundid.asn1.ASN1StreamReader;
import com.unboundid.asn1.ASN1StreamReaderSequence;
import com.unboundid.ldap.protocol.ProtocolMessages;
import com.unboundid.ldap.protocol.ProtocolOp;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.util.Debug;
import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.NotExtensible;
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
@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public abstract class GenericResponseProtocolOp
implements ProtocolOp {
    public static final byte TYPE_REFERRALS = -93;
    private static final long serialVersionUID = 3837308973105414874L;
    private final byte type;
    private final int resultCode;
    @NotNull
    private final List<String> referralURLs;
    @Nullable
    private final String diagnosticMessage;
    @Nullable
    private final String matchedDN;

    protected GenericResponseProtocolOp(byte type, int resultCode, @Nullable String matchedDN, @Nullable String diagnosticMessage, @Nullable List<String> referralURLs) {
        this.type = type;
        this.resultCode = resultCode;
        this.matchedDN = matchedDN;
        this.diagnosticMessage = diagnosticMessage;
        this.referralURLs = referralURLs == null ? Collections.emptyList() : Collections.unmodifiableList(referralURLs);
    }

    protected GenericResponseProtocolOp(@NotNull ASN1StreamReader reader) throws LDAPException {
        try {
            this.type = (byte)reader.peek();
            ASN1StreamReaderSequence opSequence = reader.beginSequence();
            this.resultCode = reader.readEnumerated();
            String s = reader.readString();
            Validator.ensureNotNull(s);
            this.matchedDN = s.isEmpty() ? null : s;
            s = reader.readString();
            Validator.ensureNotNull(s);
            this.diagnosticMessage = s.isEmpty() ? null : s;
            if (opSequence.hasMoreElements()) {
                ArrayList<String> refs = new ArrayList<String>(1);
                ASN1StreamReaderSequence refSequence = reader.beginSequence();
                while (refSequence.hasMoreElements()) {
                    refs.add(reader.readString());
                }
                this.referralURLs = Collections.unmodifiableList(refs);
            } else {
                this.referralURLs = Collections.emptyList();
            }
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ProtocolMessages.ERR_RESPONSE_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    public final int getResultCode() {
        return this.resultCode;
    }

    @Nullable
    public final String getMatchedDN() {
        return this.matchedDN;
    }

    @Nullable
    public final String getDiagnosticMessage() {
        return this.diagnosticMessage;
    }

    @NotNull
    public final List<String> getReferralURLs() {
        return this.referralURLs;
    }

    @Override
    public byte getProtocolOpType() {
        return this.type;
    }

    @Override
    public final void writeTo(@NotNull ASN1Buffer buffer) {
        ASN1BufferSequence opSequence = buffer.beginSequence(this.type);
        buffer.addEnumerated(this.resultCode);
        buffer.addOctetString(this.matchedDN);
        buffer.addOctetString(this.diagnosticMessage);
        if (!this.referralURLs.isEmpty()) {
            ASN1BufferSequence refSequence = buffer.beginSequence((byte)-93);
            for (String s : this.referralURLs) {
                buffer.addOctetString(s);
            }
            refSequence.end();
        }
        opSequence.end();
    }

    @NotNull
    public LDAPResult toLDAPResult(@Nullable Control ... controls) {
        String[] refs;
        if (this.referralURLs.isEmpty()) {
            refs = StaticUtils.NO_STRINGS;
        } else {
            refs = new String[this.referralURLs.size()];
            this.referralURLs.toArray(refs);
        }
        return new LDAPResult(-1, ResultCode.valueOf(this.resultCode), this.diagnosticMessage, this.matchedDN, refs, controls);
    }

    @NotNull
    public final String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    @Override
    public final void toString(@NotNull StringBuilder buffer) {
        buffer.append("ResponseProtocolOp(type=");
        StaticUtils.toHex(this.type, buffer);
        buffer.append(", resultCode=");
        buffer.append(this.resultCode);
        if (this.matchedDN != null) {
            buffer.append(", matchedDN='");
            buffer.append(this.matchedDN);
            buffer.append('\'');
        }
        if (this.diagnosticMessage != null) {
            buffer.append(", diagnosticMessage='");
            buffer.append(this.diagnosticMessage);
            buffer.append('\'');
        }
        if (!this.referralURLs.isEmpty()) {
            buffer.append(", referralURLs={");
            Iterator<String> iterator2 = this.referralURLs.iterator();
            while (iterator2.hasNext()) {
                buffer.append('\'');
                buffer.append(iterator2.next());
                buffer.append('\'');
                if (!iterator2.hasNext()) continue;
                buffer.append(',');
            }
            buffer.append('}');
        }
        buffer.append(')');
    }
}

