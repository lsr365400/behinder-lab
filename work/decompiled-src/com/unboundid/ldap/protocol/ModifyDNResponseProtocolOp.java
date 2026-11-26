/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.protocol;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Enumerated;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.asn1.ASN1StreamReader;
import com.unboundid.ldap.protocol.GenericResponseProtocolOp;
import com.unboundid.ldap.protocol.ProtocolMessages;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.util.Debug;
import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.ArrayList;
import java.util.List;

@InternalUseOnly
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ModifyDNResponseProtocolOp
extends GenericResponseProtocolOp {
    private static final long serialVersionUID = -8133223270933706583L;

    public ModifyDNResponseProtocolOp(int resultCode, @Nullable String matchedDN, @Nullable String diagnosticMessage, @Nullable List<String> referralURLs) {
        super((byte)109, resultCode, matchedDN, diagnosticMessage, referralURLs);
    }

    public ModifyDNResponseProtocolOp(@NotNull LDAPResult result) {
        super((byte)109, result.getResultCode().intValue(), result.getMatchedDN(), result.getDiagnosticMessage(), StaticUtils.toList(result.getReferralURLs()));
    }

    ModifyDNResponseProtocolOp(@NotNull ASN1StreamReader reader) throws LDAPException {
        super(reader);
    }

    @Override
    @NotNull
    public ASN1Element encodeProtocolOp() {
        ArrayList<ASN1Element> elements = new ArrayList<ASN1Element>(4);
        elements.add(new ASN1Enumerated(this.getResultCode()));
        String matchedDN = this.getMatchedDN();
        if (matchedDN == null) {
            elements.add(new ASN1OctetString());
        } else {
            elements.add(new ASN1OctetString(matchedDN));
        }
        String diagnosticMessage = this.getDiagnosticMessage();
        if (diagnosticMessage == null) {
            elements.add(new ASN1OctetString());
        } else {
            elements.add(new ASN1OctetString(diagnosticMessage));
        }
        List<String> referralURLs = this.getReferralURLs();
        if (!referralURLs.isEmpty()) {
            ArrayList<ASN1OctetString> refElements = new ArrayList<ASN1OctetString>(referralURLs.size());
            for (String r : referralURLs) {
                refElements.add(new ASN1OctetString(r));
            }
            elements.add(new ASN1Sequence(-93, refElements));
        }
        return new ASN1Sequence(109, elements);
    }

    @NotNull
    public static ModifyDNResponseProtocolOp decodeProtocolOp(@NotNull ASN1Element element) throws LDAPException {
        try {
            ArrayList<String> referralURLs;
            ASN1Element[] elements = ASN1Sequence.decodeAsSequence(element).elements();
            int resultCode = ASN1Enumerated.decodeAsEnumerated(elements[0]).intValue();
            String md = ASN1OctetString.decodeAsOctetString(elements[1]).stringValue();
            String matchedDN = !md.isEmpty() ? md : null;
            String dm = ASN1OctetString.decodeAsOctetString(elements[2]).stringValue();
            String diagnosticMessage = !dm.isEmpty() ? dm : null;
            if (elements.length == 4) {
                ASN1Element[] refElements = ASN1Sequence.decodeAsSequence(elements[3]).elements();
                referralURLs = new ArrayList<String>(refElements.length);
                for (ASN1Element e : refElements) {
                    referralURLs.add(ASN1OctetString.decodeAsOctetString(e).stringValue());
                }
            } else {
                referralURLs = null;
            }
            return new ModifyDNResponseProtocolOp(resultCode, matchedDN, diagnosticMessage, referralURLs);
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ProtocolMessages.ERR_MODIFY_DN_RESPONSE_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }
}

