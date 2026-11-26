/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ExtendedResult;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.extensions.ReplaceCertificateExtendedResult;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class PurgeRetiredInterServerCertificatesExtendedResult
extends ReplaceCertificateExtendedResult {
    private static final long serialVersionUID = -2354498285273313916L;

    public PurgeRetiredInterServerCertificatesExtendedResult(@NotNull ExtendedResult extendedResult) throws LDAPException {
        super(extendedResult);
    }

    public PurgeRetiredInterServerCertificatesExtendedResult(int messageID, @NotNull ResultCode resultCode, @Nullable String diagnosticMessage, @Nullable String matchedDN, @Nullable String[] referralURLs, @Nullable String toolOutput, @Nullable Control ... responseControls) {
        super(messageID, resultCode, diagnosticMessage, matchedDN, referralURLs, "1.3.6.1.4.1.30221.2.6.71", toolOutput, responseControls);
    }
}

