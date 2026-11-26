/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.protocol;

import com.unboundid.asn1.ASN1Boolean;
import com.unboundid.asn1.ASN1Buffer;
import com.unboundid.asn1.ASN1BufferSequence;
import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Enumerated;
import com.unboundid.asn1.ASN1Integer;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.asn1.ASN1StreamReader;
import com.unboundid.asn1.ASN1StreamReaderSequence;
import com.unboundid.ldap.protocol.ProtocolMessages;
import com.unboundid.ldap.protocol.ProtocolOp;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DereferencePolicy;
import com.unboundid.ldap.sdk.Filter;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.SearchRequest;
import com.unboundid.ldap.sdk.SearchScope;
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
public final class SearchRequestProtocolOp
implements ProtocolOp {
    private static final long serialVersionUID = -8521750809606744181L;
    private final boolean typesOnly;
    @NotNull
    private final DereferencePolicy derefPolicy;
    @NotNull
    private final Filter filter;
    private final int sizeLimit;
    private final int timeLimit;
    @NotNull
    private final List<String> attributes;
    @NotNull
    private final SearchScope scope;
    @NotNull
    private final String baseDN;

    public SearchRequestProtocolOp(@NotNull String baseDN, @NotNull SearchScope scope, @NotNull DereferencePolicy derefPolicy, int sizeLimit, int timeLimit, boolean typesOnly, @NotNull Filter filter, @Nullable List<String> attributes) {
        this.scope = scope;
        this.derefPolicy = derefPolicy;
        this.typesOnly = typesOnly;
        this.filter = filter;
        this.baseDN = baseDN == null ? "" : baseDN;
        this.sizeLimit = sizeLimit > 0 ? sizeLimit : 0;
        this.timeLimit = timeLimit > 0 ? timeLimit : 0;
        this.attributes = attributes == null ? Collections.emptyList() : Collections.unmodifiableList(attributes);
    }

    public SearchRequestProtocolOp(@NotNull SearchRequest request) {
        this.baseDN = request.getBaseDN();
        this.scope = request.getScope();
        this.derefPolicy = request.getDereferencePolicy();
        this.sizeLimit = request.getSizeLimit();
        this.timeLimit = request.getTimeLimitSeconds();
        this.typesOnly = request.typesOnly();
        this.filter = request.getFilter();
        this.attributes = request.getAttributeList();
    }

    SearchRequestProtocolOp(@NotNull ASN1StreamReader reader) throws LDAPException {
        try {
            reader.beginSequence();
            this.baseDN = reader.readString();
            this.scope = SearchScope.valueOf(reader.readEnumerated());
            this.derefPolicy = DereferencePolicy.valueOf(reader.readEnumerated());
            this.sizeLimit = reader.readInteger();
            this.timeLimit = reader.readInteger();
            this.typesOnly = reader.readBoolean();
            this.filter = Filter.readFrom(reader);
            ArrayList<String> attrs = new ArrayList<String>(5);
            ASN1StreamReaderSequence attrSequence = reader.beginSequence();
            while (attrSequence.hasMoreElements()) {
                attrs.add(reader.readString());
            }
            this.attributes = Collections.unmodifiableList(attrs);
        } catch (LDAPException le) {
            Debug.debugException(le);
            throw le;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ProtocolMessages.ERR_SEARCH_REQUEST_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    public String getBaseDN() {
        return this.baseDN;
    }

    @NotNull
    public SearchScope getScope() {
        return this.scope;
    }

    @NotNull
    public DereferencePolicy getDerefPolicy() {
        return this.derefPolicy;
    }

    public int getSizeLimit() {
        return this.sizeLimit;
    }

    public int getTimeLimit() {
        return this.timeLimit;
    }

    public boolean typesOnly() {
        return this.typesOnly;
    }

    @NotNull
    public Filter getFilter() {
        return this.filter;
    }

    @NotNull
    public List<String> getAttributes() {
        return this.attributes;
    }

    @Override
    public byte getProtocolOpType() {
        return 99;
    }

    @Override
    @NotNull
    public ASN1Element encodeProtocolOp() {
        ArrayList<ASN1OctetString> attrElements = new ArrayList<ASN1OctetString>(this.attributes.size());
        for (String attribute : this.attributes) {
            attrElements.add(new ASN1OctetString(attribute));
        }
        return new ASN1Sequence(99, new ASN1OctetString(this.baseDN), new ASN1Enumerated(this.scope.intValue()), new ASN1Enumerated(this.derefPolicy.intValue()), new ASN1Integer(this.sizeLimit), new ASN1Integer(this.timeLimit), new ASN1Boolean(this.typesOnly), this.filter.encode(), new ASN1Sequence(attrElements));
    }

    @NotNull
    public static SearchRequestProtocolOp decodeProtocolOp(@NotNull ASN1Element element) throws LDAPException {
        try {
            ASN1Element[] elements = ASN1Sequence.decodeAsSequence(element).elements();
            String baseDN = ASN1OctetString.decodeAsOctetString(elements[0]).stringValue();
            SearchScope scope = SearchScope.valueOf(ASN1Enumerated.decodeAsEnumerated(elements[1]).intValue());
            DereferencePolicy derefPolicy = DereferencePolicy.valueOf(ASN1Enumerated.decodeAsEnumerated(elements[2]).intValue());
            int sizeLimit = ASN1Integer.decodeAsInteger(elements[3]).intValue();
            int timeLimit = ASN1Integer.decodeAsInteger(elements[4]).intValue();
            boolean typesOnly = ASN1Boolean.decodeAsBoolean(elements[5]).booleanValue();
            Filter filter = Filter.decode(elements[6]);
            ASN1Element[] attrElements = ASN1Sequence.decodeAsSequence(elements[7]).elements();
            ArrayList<String> attributes = new ArrayList<String>(attrElements.length);
            for (ASN1Element e : attrElements) {
                attributes.add(ASN1OctetString.decodeAsOctetString(e).stringValue());
            }
            return new SearchRequestProtocolOp(baseDN, scope, derefPolicy, sizeLimit, timeLimit, typesOnly, filter, attributes);
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ProtocolMessages.ERR_SEARCH_REQUEST_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @Override
    public void writeTo(@NotNull ASN1Buffer buffer) {
        ASN1BufferSequence opSequence = buffer.beginSequence((byte)99);
        buffer.addOctetString(this.baseDN);
        buffer.addEnumerated(this.scope.intValue());
        buffer.addEnumerated(this.derefPolicy.intValue());
        buffer.addInteger(this.sizeLimit);
        buffer.addInteger(this.timeLimit);
        buffer.addBoolean(this.typesOnly);
        this.filter.writeTo(buffer);
        ASN1BufferSequence attrSequence = buffer.beginSequence();
        for (String s : this.attributes) {
            buffer.addOctetString(s);
        }
        attrSequence.end();
        opSequence.end();
    }

    @NotNull
    public SearchRequest toSearchRequest(@Nullable Control ... controls) {
        String[] attrArray = new String[this.attributes.size()];
        this.attributes.toArray(attrArray);
        return new SearchRequest(null, controls, this.baseDN, this.scope, this.derefPolicy, this.sizeLimit, this.timeLimit, this.typesOnly, this.filter, attrArray);
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("SearchRequestProtocolOp(baseDN='");
        buffer.append(this.baseDN);
        buffer.append("', scope='");
        buffer.append(this.scope.toString());
        buffer.append("', derefPolicy='");
        buffer.append(this.derefPolicy.toString());
        buffer.append("', sizeLimit=");
        buffer.append(this.sizeLimit);
        buffer.append(", timeLimit=");
        buffer.append(this.timeLimit);
        buffer.append(", typesOnly=");
        buffer.append(this.typesOnly);
        buffer.append(", filter='");
        this.filter.toString(buffer);
        buffer.append("', attributes={");
        Iterator<String> iterator2 = this.attributes.iterator();
        while (iterator2.hasNext()) {
            buffer.append(iterator2.next());
            if (!iterator2.hasNext()) continue;
            buffer.append(',');
        }
        buffer.append("})");
    }
}

