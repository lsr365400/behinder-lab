/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.BindResult;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.SASLBindRequest;
import com.unboundid.ldap.sdk.ToCodeArgHelper;
import com.unboundid.ldap.sdk.ToCodeHelper;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;
import java.util.List;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class PLAINBindRequest
extends SASLBindRequest {
    @NotNull
    public static final String PLAIN_MECHANISM_NAME = "PLAIN";
    private static final long serialVersionUID = -5186140710317748684L;
    @NotNull
    private final ASN1OctetString password;
    @NotNull
    private final String authenticationID;
    @Nullable
    private final String authorizationID;

    public PLAINBindRequest(@NotNull String authenticationID, @NotNull String password) {
        this(authenticationID, null, new ASN1OctetString(password), NO_CONTROLS);
        Validator.ensureNotNull(password);
    }

    public PLAINBindRequest(@NotNull String authenticationID, @NotNull byte[] password) {
        this(authenticationID, null, new ASN1OctetString(password), NO_CONTROLS);
        Validator.ensureNotNull(password);
    }

    public PLAINBindRequest(@NotNull String authenticationID, @NotNull ASN1OctetString password) {
        this(authenticationID, null, password, NO_CONTROLS);
    }

    public PLAINBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull String password) {
        this(authenticationID, authorizationID, new ASN1OctetString(password), NO_CONTROLS);
        Validator.ensureNotNull(password);
    }

    public PLAINBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull byte[] password) {
        this(authenticationID, authorizationID, new ASN1OctetString(password), NO_CONTROLS);
        Validator.ensureNotNull(password);
    }

    public PLAINBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull ASN1OctetString password) {
        this(authenticationID, authorizationID, password, NO_CONTROLS);
    }

    public PLAINBindRequest(@NotNull String authenticationID, @NotNull String password, @Nullable Control ... controls) {
        this(authenticationID, null, new ASN1OctetString(password), controls);
        Validator.ensureNotNull(password);
    }

    public PLAINBindRequest(@NotNull String authenticationID, @NotNull byte[] password, @Nullable Control ... controls) {
        this(authenticationID, null, new ASN1OctetString(password), controls);
        Validator.ensureNotNull(password);
    }

    public PLAINBindRequest(@NotNull String authenticationID, @NotNull ASN1OctetString password, @Nullable Control ... controls) {
        this(authenticationID, null, password, controls);
    }

    public PLAINBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull String password, @Nullable Control ... controls) {
        this(authenticationID, authorizationID, new ASN1OctetString(password), controls);
        Validator.ensureNotNull(password);
    }

    public PLAINBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull byte[] password, @Nullable Control ... controls) {
        this(authenticationID, authorizationID, new ASN1OctetString(password), controls);
        Validator.ensureNotNull(password);
    }

    public PLAINBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull ASN1OctetString password, @Nullable Control ... controls) {
        super(controls);
        Validator.ensureNotNull(authenticationID, password);
        this.authenticationID = authenticationID;
        this.authorizationID = authorizationID;
        this.password = password;
    }

    @Override
    @NotNull
    public String getSASLMechanismName() {
        return PLAIN_MECHANISM_NAME;
    }

    @NotNull
    public String getAuthenticationID() {
        return this.authenticationID;
    }

    @Nullable
    public String getAuthorizationID() {
        return this.authorizationID;
    }

    @NotNull
    public String getPasswordString() {
        return this.password.stringValue();
    }

    @NotNull
    public byte[] getPasswordBytes() {
        return this.password.getValue();
    }

    @Override
    @NotNull
    protected BindResult process(@NotNull LDAPConnection connection, int depth) throws LDAPException {
        byte[] authZIDBytes = StaticUtils.getBytes(this.authorizationID);
        byte[] authNIDBytes = StaticUtils.getBytes(this.authenticationID);
        byte[] passwordBytes = this.password.getValue();
        byte[] credBytes = new byte[2 + authZIDBytes.length + authNIDBytes.length + passwordBytes.length];
        System.arraycopy(authZIDBytes, 0, credBytes, 0, authZIDBytes.length);
        int pos = authZIDBytes.length + 1;
        System.arraycopy(authNIDBytes, 0, credBytes, pos, authNIDBytes.length);
        System.arraycopy(passwordBytes, 0, credBytes, pos += authNIDBytes.length + 1, passwordBytes.length);
        return this.sendBindRequest(connection, "", new ASN1OctetString(credBytes), this.getControls(), this.getResponseTimeoutMillis(connection));
    }

    @Override
    @NotNull
    public PLAINBindRequest getRebindRequest(@NotNull String host, int port) {
        return new PLAINBindRequest(this.authenticationID, this.authorizationID, this.password, this.getControls());
    }

    @Override
    @NotNull
    public PLAINBindRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public PLAINBindRequest duplicate(@Nullable Control[] controls) {
        PLAINBindRequest bindRequest = new PLAINBindRequest(this.authenticationID, this.authorizationID, this.password, controls);
        bindRequest.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return bindRequest;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        Control[] controls;
        buffer.append("PLAINBindRequest(authenticationID='");
        buffer.append(this.authenticationID);
        buffer.append('\'');
        if (this.authorizationID != null) {
            buffer.append(", authorizationID='");
            buffer.append(this.authorizationID);
            buffer.append('\'');
        }
        if ((controls = this.getControls()).length > 0) {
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
        constructorArgs.add(ToCodeArgHelper.createString(this.authenticationID, "Authentication ID"));
        constructorArgs.add(ToCodeArgHelper.createString(this.authorizationID, "Authorization ID"));
        constructorArgs.add(ToCodeArgHelper.createString("---redacted-password---", "Bind Password"));
        Control[] controls = this.getControls();
        if (controls.length > 0) {
            constructorArgs.add(ToCodeArgHelper.createControlArray(controls, "Bind Controls"));
        }
        ToCodeHelper.generateMethodCall(lineList, indentSpaces, "PLAINBindRequest", requestID + "Request", "new PLAINBindRequest", constructorArgs);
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

