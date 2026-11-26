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
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.SearchResultReference;
import com.unboundid.util.Debug;
import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

@InternalUseOnly
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class SearchResultReferenceProtocolOp
implements ProtocolOp {
    private static final long serialVersionUID = -1526778443581862609L;
    @NotNull
    private final List<String> referralURLs;

    public SearchResultReferenceProtocolOp(@NotNull List<String> referralURLs) {
        this.referralURLs = Collections.unmodifiableList(referralURLs);
    }

    public SearchResultReferenceProtocolOp(@NotNull SearchResultReference reference) {
        this.referralURLs = StaticUtils.toList(reference.getReferralURLs());
    }

    SearchResultReferenceProtocolOp(@NotNull ASN1StreamReader reader) throws LDAPException {
        try {
            ArrayList<String> refs = new ArrayList<String>(5);
            ASN1StreamReaderSequence refSequence = reader.beginSequence();
            while (refSequence.hasMoreElements()) {
                refs.add(reader.readString());
            }
            this.referralURLs = Collections.unmodifiableList(refs);
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ProtocolMessages.ERR_SEARCH_REFERENCE_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    public List<String> getReferralURLs() {
        return this.referralURLs;
    }

    @Override
    public byte getProtocolOpType() {
        return 115;
    }

    @Override
    @NotNull
    public ASN1Element encodeProtocolOp() {
        ArrayList<ASN1OctetString> urlElements = new ArrayList<ASN1OctetString>(this.referralURLs.size());
        for (String url : this.referralURLs) {
            urlElements.add(new ASN1OctetString(url));
        }
        return new ASN1Sequence(115, urlElements);
    }

    @NotNull
    public static SearchResultReferenceProtocolOp decodeProtocolOp(@NotNull ASN1Element element) throws LDAPException {
        try {
            ASN1Element[] urlElements = ASN1Sequence.decodeAsSequence(element).elements();
            ArrayList<String> referralURLs = new ArrayList<String>(urlElements.length);
            for (ASN1Element e : urlElements) {
                referralURLs.add(ASN1OctetString.decodeAsOctetString(e).stringValue());
            }
            return new SearchResultReferenceProtocolOp(referralURLs);
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ProtocolMessages.ERR_SEARCH_REFERENCE_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @Override
    public void writeTo(@NotNull ASN1Buffer buffer) {
        ASN1BufferSequence opSequence = buffer.beginSequence((byte)115);
        for (String s : this.referralURLs) {
            buffer.addOctetString(s);
        }
        opSequence.end();
    }

    @NotNull
    public SearchResultReference toSearchResultReference(@Nullable Control ... controls) {
        String[] referralArray = new String[this.referralURLs.size()];
        this.referralURLs.toArray(referralArray);
        return new SearchResultReference(referralArray, controls);
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("SearchResultReferenceProtocolOp(referralURLs={");
        Iterator<String> iterator2 = this.referralURLs.iterator();
        while (iterator2.hasNext()) {
            buffer.append('\'');
            buffer.append(iterator2.next());
            buffer.append('\'');
            if (!iterator2.hasNext()) continue;
            buffer.append(',');
        }
        buffer.append("})");
    }
}

