/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.BindResult;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.InternalSDKHelper;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.SASLBindRequest;
import com.unboundid.ldap.sdk.ToCodeArgHelper;
import com.unboundid.ldap.sdk.ToCodeHelper;
import com.unboundid.ldap.sdk.unboundidds.UnboundIDDSMessages;
import com.unboundid.util.Debug;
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
public final class UnboundIDDeliveredOTPBindRequest
extends SASLBindRequest {
    @NotNull
    public static final String UNBOUNDID_DELIVERED_OTP_MECHANISM_NAME = "UNBOUNDID-DELIVERED-OTP";
    private static final byte TYPE_AUTHENTICATION_ID = -128;
    private static final byte TYPE_AUTHORIZATION_ID = -127;
    private static final byte TYPE_OTP = -126;
    private static final long serialVersionUID = 8148101285676071058L;
    private volatile int messageID = -1;
    @NotNull
    private final String authenticationID;
    @Nullable
    private final String authorizationID;
    @NotNull
    private final String oneTimePassword;

    public UnboundIDDeliveredOTPBindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull String oneTimePassword, @Nullable Control ... controls) {
        super(controls);
        Validator.ensureNotNull(authenticationID);
        Validator.ensureNotNull(oneTimePassword);
        this.authenticationID = authenticationID;
        this.authorizationID = authorizationID;
        this.oneTimePassword = oneTimePassword;
    }

    @NotNull
    public static UnboundIDDeliveredOTPBindRequest decodeSASLCredentials(@NotNull ASN1OctetString saslCredentials, @Nullable Control ... controls) throws LDAPException {
        String authenticationID = null;
        String authorizationID = null;
        String oneTimePassword = null;
        try {
            ASN1Sequence s = ASN1Sequence.decodeAsSequence(saslCredentials.getValue());
            block7: for (ASN1Element e : s.elements()) {
                switch (e.getType()) {
                    case -128: {
                        authenticationID = e.decodeAsOctetString().stringValue();
                        continue block7;
                    }
                    case -127: {
                        authorizationID = e.decodeAsOctetString().stringValue();
                        continue block7;
                    }
                    case -126: {
                        oneTimePassword = e.decodeAsOctetString().stringValue();
                        continue block7;
                    }
                    default: {
                        throw new LDAPException(ResultCode.DECODING_ERROR, UnboundIDDSMessages.ERR_DOTP_DECODE_INVALID_ELEMENT_TYPE.get(StaticUtils.toHex(e.getType())));
                    }
                }
            }
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, UnboundIDDSMessages.ERR_DOTP_DECODE_ERROR.get(StaticUtils.getExceptionMessage(e)), e);
        }
        if (authenticationID == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, UnboundIDDSMessages.ERR_DOTP_DECODE_MISSING_AUTHN_ID.get());
        }
        if (oneTimePassword == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, UnboundIDDSMessages.ERR_DOTP_DECODE_MISSING_OTP.get());
        }
        return new UnboundIDDeliveredOTPBindRequest(authenticationID, authorizationID, oneTimePassword, controls);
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
    public String getOneTimePassword() {
        return this.oneTimePassword;
    }

    @Override
    @NotNull
    protected BindResult process(@NotNull LDAPConnection connection, int depth) throws LDAPException {
        this.messageID = InternalSDKHelper.nextMessageID(connection);
        return this.sendBindRequest(connection, "", UnboundIDDeliveredOTPBindRequest.encodeCredentials(this.authenticationID, this.authorizationID, this.oneTimePassword), this.getControls(), this.getResponseTimeoutMillis(connection));
    }

    @NotNull
    public static ASN1OctetString encodeCredentials(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull String oneTimePassword) {
        Validator.ensureNotNull(authenticationID);
        Validator.ensureNotNull(oneTimePassword);
        ArrayList<ASN1OctetString> elements = new ArrayList<ASN1OctetString>(3);
        elements.add(new ASN1OctetString(-128, authenticationID));
        if (authorizationID != null) {
            elements.add(new ASN1OctetString(-127, authorizationID));
        }
        elements.add(new ASN1OctetString(-126, oneTimePassword));
        return new ASN1OctetString(new ASN1Sequence(elements).encode());
    }

    @Override
    @NotNull
    public UnboundIDDeliveredOTPBindRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public UnboundIDDeliveredOTPBindRequest duplicate(@Nullable Control[] controls) {
        UnboundIDDeliveredOTPBindRequest bindRequest = new UnboundIDDeliveredOTPBindRequest(this.authenticationID, this.authorizationID, this.oneTimePassword, controls);
        bindRequest.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return bindRequest;
    }

    @Override
    @NotNull
    public String getSASLMechanismName() {
        return UNBOUNDID_DELIVERED_OTP_MECHANISM_NAME;
    }

    @Override
    public int getLastMessageID() {
        return this.messageID;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        Control[] controls;
        buffer.append("UnboundDeliveredOTPBindRequest(authID='");
        buffer.append(this.authenticationID);
        buffer.append("', ");
        if (this.authorizationID != null) {
            buffer.append("authzID='");
            buffer.append(this.authorizationID);
            buffer.append("', ");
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
        constructorArgs.add(ToCodeArgHelper.createString("---redacted-otp---", "One-Time Password"));
        Control[] controls = this.getControls();
        if (controls.length > 0) {
            constructorArgs.add(ToCodeArgHelper.createControlArray(controls, "Bind Controls"));
        }
        ToCodeHelper.generateMethodCall(lineList, indentSpaces, "UnboundIDDeliveredOTPBindRequest", requestID + "Request", "new UnboundIDDeliveredOTPBindRequest", constructorArgs);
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

