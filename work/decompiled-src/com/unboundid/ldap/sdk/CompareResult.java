/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1StreamReader;
import com.unboundid.asn1.ASN1StreamReaderSequence;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class CompareResult
extends LDAPResult {
    private static final long serialVersionUID = -6061844770039020617L;

    public CompareResult(@NotNull LDAPResult ldapResult) {
        super(ldapResult);
    }

    public CompareResult(@NotNull LDAPException exception) {
        super(exception.toLDAPResult());
    }

    public CompareResult(int messageID, @NotNull ResultCode resultCode, @Nullable String diagnosticMessage, @Nullable String matchedDN, @Nullable String[] referralURLs, @Nullable Control[] responseControls) {
        super(messageID, resultCode, diagnosticMessage, matchedDN, referralURLs, responseControls);
    }

    @NotNull
    static CompareResult readCompareResultFrom(int messageID, @NotNull ASN1StreamReaderSequence messageSequence, @NotNull ASN1StreamReader reader) throws LDAPException {
        return new CompareResult(LDAPResult.readLDAPResultFrom(messageID, messageSequence, reader));
    }

    public boolean compareMatched() {
        return this.getResultCode().equals(ResultCode.COMPARE_TRUE);
    }
}

