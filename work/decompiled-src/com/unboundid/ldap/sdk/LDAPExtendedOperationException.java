/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ExtendedResult;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotExtensible
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public class LDAPExtendedOperationException
extends LDAPException {
    private static final long serialVersionUID = -5674215690199642408L;
    @NotNull
    private final ExtendedResult extendedResult;

    public LDAPExtendedOperationException(@NotNull ExtendedResult extendedResult) {
        super(extendedResult);
        this.extendedResult = extendedResult;
    }

    @Override
    @NotNull
    public LDAPResult toLDAPResult() {
        return this.extendedResult;
    }

    @NotNull
    public ExtendedResult getExtendedResult() {
        return this.extendedResult;
    }

    @Nullable
    public String getResponseOID() {
        return this.extendedResult.getOID();
    }

    @Nullable
    public ASN1OctetString getResponseValue() {
        return this.extendedResult.getValue();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        super.toString(buffer);
    }

    @Override
    public void toString(@NotNull StringBuilder buffer, boolean includeCause, boolean includeStackTrace) {
        Control[] responseControls;
        String[] referralURLs;
        String matchedDN;
        String responseName;
        String responseOID;
        buffer.append("LDAPException(resultCode=");
        buffer.append(this.getResultCode());
        String errorMessage = this.getMessage();
        String diagnosticMessage = this.getDiagnosticMessage();
        if (errorMessage != null && !errorMessage.equals(diagnosticMessage)) {
            buffer.append(", errorMessage='");
            buffer.append(errorMessage);
            buffer.append('\'');
        }
        if ((responseOID = this.getResponseOID()) != null) {
            buffer.append(", responseOID='");
            buffer.append(responseOID);
            buffer.append('\'');
        }
        if ((responseName = this.extendedResult.getExtendedResultName()) != null && !responseName.equals(responseOID)) {
            buffer.append(", responseName='");
            buffer.append(responseName);
            buffer.append('\'');
        }
        if (diagnosticMessage != null) {
            buffer.append(", diagnosticMessage='");
            buffer.append(diagnosticMessage);
            buffer.append('\'');
        }
        if ((matchedDN = this.getMatchedDN()) != null) {
            buffer.append(", matchedDN='");
            buffer.append(matchedDN);
            buffer.append('\'');
        }
        if ((referralURLs = this.getReferralURLs()).length > 0) {
            buffer.append(", referralURLs={");
            for (int i = 0; i < referralURLs.length; ++i) {
                if (i > 0) {
                    buffer.append(", ");
                }
                buffer.append('\'');
                buffer.append(referralURLs[i]);
                buffer.append('\'');
            }
            buffer.append('}');
        }
        if ((responseControls = this.getResponseControls()).length > 0) {
            buffer.append(", responseControls={");
            for (int i = 0; i < responseControls.length; ++i) {
                if (i > 0) {
                    buffer.append(", ");
                }
                buffer.append(responseControls[i]);
            }
            buffer.append('}');
        }
        if (includeStackTrace) {
            buffer.append(", trace='");
            StaticUtils.getStackTrace(this.getStackTrace(), buffer);
            buffer.append('\'');
        }
        String ldapSDKVersionString = ", ldapSDKVersion=6.0.3, revision=405ee52a554f9867e81d4598a5b2f97beabeb29a";
        if (buffer.indexOf(", ldapSDKVersion=6.0.3, revision=405ee52a554f9867e81d4598a5b2f97beabeb29a") < 0) {
            buffer.append(", ldapSDKVersion=6.0.3, revision=405ee52a554f9867e81d4598a5b2f97beabeb29a");
        }
        buffer.append(')');
    }
}

