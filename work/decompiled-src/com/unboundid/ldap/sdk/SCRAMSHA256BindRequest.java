/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.SCRAMBindRequest;
import com.unboundid.ldap.sdk.ToCodeArgHelper;
import com.unboundid.ldap.sdk.ToCodeHelper;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.ArrayList;
import java.util.List;

@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class SCRAMSHA256BindRequest
extends SCRAMBindRequest {
    @NotNull
    public static final String SCRAM_SHA_256_MECHANISM_NAME = "SCRAM-SHA-256";
    private static final long serialVersionUID = -4396660110665214258L;

    public SCRAMSHA256BindRequest(@NotNull String username, @NotNull String password, @Nullable Control ... controls) {
        super(username, new ASN1OctetString(password), controls);
    }

    public SCRAMSHA256BindRequest(@NotNull String username, @NotNull byte[] password, @Nullable Control ... controls) {
        super(username, new ASN1OctetString(password), controls);
    }

    @Override
    @NotNull
    public String getSASLMechanismName() {
        return SCRAM_SHA_256_MECHANISM_NAME;
    }

    @Override
    @NotNull
    protected String getDigestAlgorithmName() {
        return "SHA-256";
    }

    @Override
    @NotNull
    protected String getMACAlgorithmName() {
        return "HmacSHA256";
    }

    @Override
    @NotNull
    public SCRAMSHA256BindRequest getRebindRequest(@NotNull String host, int port) {
        return this.duplicate();
    }

    @Override
    @NotNull
    public SCRAMSHA256BindRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public SCRAMSHA256BindRequest duplicate(@Nullable Control[] controls) {
        return new SCRAMSHA256BindRequest(this.getUsername(), this.getPasswordBytes(), controls);
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("SCRAMSHA256BindRequest(username='");
        buffer.append(this.getUsername());
        buffer.append('\'');
        Control[] controls = this.getControls();
        if (controls.length > 0) {
            buffer.append(", controls={");
            for (int i = 0; i < controls.length; ++i) {
                if (i > 0) {
                    buffer.append(", ");
                }
                buffer.append(controls[i]);
            }
            buffer.append('}');
        }
        buffer.append(')');
    }

    @Override
    public void toCode(@NotNull List<String> lineList, @NotNull String requestID, int indentSpaces, boolean includeProcessing) {
        ArrayList<ToCodeArgHelper> constructorArgs = new ArrayList<ToCodeArgHelper>(4);
        constructorArgs.add(ToCodeArgHelper.createString(this.getUsername(), "Username"));
        constructorArgs.add(ToCodeArgHelper.createString("---redacted-password---", "Password"));
        Control[] controls = this.getControls();
        if (controls.length > 0) {
            constructorArgs.add(ToCodeArgHelper.createControlArray(controls, "Bind Controls"));
        }
        ToCodeHelper.generateMethodCall(lineList, indentSpaces, "SCRAMSHA256BindRequest", requestID + "Request", "new SCRAMSHA256BindRequest", constructorArgs);
        if (includeProcessing) {
            StringBuilder buffer = new StringBuilder();
            for (int i = 0; i < indentSpaces; ++i) {
                buffer.append(' ');
            }
            String indent = buffer.toString();
            lineList.add("");
            lineList.add(indent + "try");
            lineList.add(indent + '{');
            lineList.add(indent + "  BindResult " + requestID + "Result = connection.bind(" + requestID + "Request);");
            lineList.add(indent + "  // The bind was processed successfully.");
            lineList.add(indent + '}');
            lineList.add(indent + "catch (LDAPException e)");
            lineList.add(indent + '{');
            lineList.add(indent + "  // The bind failed.  Maybe the following will " + "help explain why.");
            lineList.add(indent + "  // Note that the connection is now likely in " + "an unauthenticated state.");
            lineList.add(indent + "  ResultCode resultCode = e.getResultCode();");
            lineList.add(indent + "  String message = e.getMessage();");
            lineList.add(indent + "  String matchedDN = e.getMatchedDN();");
            lineList.add(indent + "  String[] referralURLs = e.getReferralURLs();");
            lineList.add(indent + "  Control[] responseControls = " + "e.getResponseControls();");
            lineList.add(indent + '}');
        }
    }
}

