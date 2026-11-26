/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ToCodeArgHelper;
import com.unboundid.ldap.sdk.ToCodeHelper;
import com.unboundid.ldap.sdk.unboundidds.OneTimePassword;
import com.unboundid.ldap.sdk.unboundidds.UnboundIDTOTPBindRequest;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class ReusableTOTPBindRequest
extends UnboundIDTOTPBindRequest {
    private static final long serialVersionUID = -8283436883838802510L;
    @NotNull
    private final byte[] sharedSecret;
    private final int totpIntervalDurationSeconds;
    private final int totpNumDigits;

    public ReusableTOTPBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull byte[] sharedSecret, @Nullable String staticPassword, @Nullable Control ... controls) {
        this(authenticationID, authorizationID, sharedSecret, staticPassword, 30, 6, controls);
    }

    public ReusableTOTPBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull byte[] sharedSecret, @Nullable byte[] staticPassword, @Nullable Control ... controls) {
        this(authenticationID, authorizationID, sharedSecret, staticPassword, 30, 6, controls);
    }

    public ReusableTOTPBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull byte[] sharedSecret, @Nullable String staticPassword, int totpIntervalDurationSeconds, int totpNumDigits, @Nullable Control ... controls) {
        super(authenticationID, authorizationID, staticPassword, controls);
        Validator.ensureTrue(totpIntervalDurationSeconds > 0);
        Validator.ensureTrue(totpNumDigits >= 6 && totpNumDigits <= 8);
        this.sharedSecret = sharedSecret;
        this.totpIntervalDurationSeconds = totpIntervalDurationSeconds;
        this.totpNumDigits = totpNumDigits;
    }

    public ReusableTOTPBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull byte[] sharedSecret, @Nullable byte[] staticPassword, int totpIntervalDurationSeconds, int totpNumDigits, @Nullable Control ... controls) {
        super(authenticationID, authorizationID, staticPassword, controls);
        Validator.ensureTrue(totpIntervalDurationSeconds > 0);
        Validator.ensureTrue(totpNumDigits >= 6 && totpNumDigits <= 8);
        this.sharedSecret = sharedSecret;
        this.totpIntervalDurationSeconds = totpIntervalDurationSeconds;
        this.totpNumDigits = totpNumDigits;
    }

    private ReusableTOTPBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull byte[] sharedSecret, @Nullable ASN1OctetString staticPassword, int totpIntervalDurationSeconds, int totpNumDigits, @Nullable Control ... controls) {
        super(authenticationID, authorizationID, staticPassword, controls);
        this.sharedSecret = sharedSecret;
        this.totpIntervalDurationSeconds = totpIntervalDurationSeconds;
        this.totpNumDigits = totpNumDigits;
    }

    @NotNull
    public byte[] getSharedSecret() {
        return this.sharedSecret;
    }

    public int getTOTPIntervalDurationSeconds() {
        return this.totpIntervalDurationSeconds;
    }

    public int getTOTPNumDigits() {
        return this.totpNumDigits;
    }

    @Override
    @NotNull
    protected ASN1OctetString getSASLCredentials() throws LDAPException {
        String totpPassword = OneTimePassword.totp(this.sharedSecret, System.currentTimeMillis(), this.totpIntervalDurationSeconds, this.totpNumDigits);
        return ReusableTOTPBindRequest.encodeCredentials(this.getAuthenticationID(), this.getAuthorizationID(), totpPassword, this.getStaticPassword());
    }

    @Override
    @NotNull
    public ReusableTOTPBindRequest getRebindRequest(@NotNull String host, int port) {
        return this.duplicate();
    }

    @Override
    @NotNull
    public ReusableTOTPBindRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public ReusableTOTPBindRequest duplicate(@Nullable Control[] controls) {
        ReusableTOTPBindRequest bindRequest = new ReusableTOTPBindRequest(this.getAuthenticationID(), this.getAuthorizationID(), this.sharedSecret, this.getStaticPassword(), this.totpIntervalDurationSeconds, this.totpNumDigits, controls);
        bindRequest.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return bindRequest;
    }

    @Override
    public void toCode(@NotNull List<String> lineList, @NotNull String requestID, int indentSpaces, boolean includeProcessing) {
        ArrayList<ToCodeArgHelper> constructorArgs = new ArrayList<ToCodeArgHelper>(7);
        constructorArgs.add(ToCodeArgHelper.createString(this.getAuthenticationID(), "Authentication ID"));
        constructorArgs.add(ToCodeArgHelper.createString(this.getAuthorizationID(), "Authorization ID"));
        constructorArgs.add(ToCodeArgHelper.createByteArray("---redacted-secret---".getBytes(StandardCharsets.UTF_8), true, "Shared Secret"));
        constructorArgs.add(ToCodeArgHelper.createString(this.getStaticPassword() == null ? "null" : "---redacted-password---", "Static Password"));
        constructorArgs.add(ToCodeArgHelper.createInteger(this.totpIntervalDurationSeconds, "Interval Duration (seconds)"));
        constructorArgs.add(ToCodeArgHelper.createInteger(this.totpNumDigits, "Number of TOTP Digits"));
        Control[] controls = this.getControls();
        if (controls.length > 0) {
            constructorArgs.add(ToCodeArgHelper.createControlArray(controls, "Bind Controls"));
        }
        ToCodeHelper.generateMethodCall(lineList, indentSpaces, "ReusableTOTPBindRequest", requestID + "Request", "new ReusableTOTPBindRequest", constructorArgs);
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

