/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds;

import com.unboundid.asn1.ASN1Boolean;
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
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class UnboundIDExternallyProcessedAuthenticationBindRequest
extends SASLBindRequest {
    @NotNull
    public static final String UNBOUNDID_EXTERNALLY_PROCESSED_AUTH_MECHANISM_NAME = "UNBOUNDID-EXTERNALLY-PROCESSED-AUTHENTICATION";
    private static final byte TYPE_AUTHENTICATION_ID = -128;
    private static final byte TYPE_EXTERNAL_MECHANISM_NAME = -127;
    private static final byte TYPE_EXTERNAL_AUTH_WAS_SUCCESSFUL = -126;
    private static final byte TYPE_EXTERNAL_AUTH_FAILURE_REASON = -125;
    private static final byte TYPE_EXTERNAL_AUTH_WAS_PASSWORD_BASED = -124;
    private static final byte TYPE_EXTERNAL_AUTH_WAS_SECURE = -123;
    private static final byte TYPE_END_CLIENT_IP_ADDRESS = -122;
    private static final byte TYPE_ADDITIONAL_ACCESS_LOG_PROPERTIES = -89;
    private static final long serialVersionUID = -4312237491980971019L;
    @Nullable
    private volatile ASN1OctetString encodedCredentials;
    private final boolean externalAuthWasPasswordBased;
    private final boolean externalAuthWasSecure;
    private final boolean externalAuthWasSuccessful;
    private volatile int messageID;
    @NotNull
    private final Map<String, String> additionalAccessLogProperties;
    @NotNull
    private final String authenticationID;
    @Nullable
    private final String endClientIPAddress;
    @Nullable
    private final String externalAuthFailureReason;
    @NotNull
    private final String externalMechanismName;

    public UnboundIDExternallyProcessedAuthenticationBindRequest(@NotNull String authenticationID, @NotNull String externalMechanismName, boolean externalAuthWasSuccessful, @Nullable String externalAuthFailureReason, boolean externalAuthWasPasswordBased, boolean externalAuthWasSecure, @Nullable String endClientIPAddress, @Nullable Map<String, String> additionalAccessLogProperties, @Nullable Control ... controls) {
        super(controls);
        Validator.ensureNotNull(authenticationID);
        Validator.ensureNotNull(externalMechanismName);
        this.authenticationID = authenticationID;
        this.externalMechanismName = externalMechanismName;
        this.externalAuthWasSuccessful = externalAuthWasSuccessful;
        this.externalAuthFailureReason = externalAuthFailureReason;
        this.externalAuthWasPasswordBased = externalAuthWasPasswordBased;
        this.externalAuthWasSecure = externalAuthWasSecure;
        this.endClientIPAddress = endClientIPAddress;
        this.additionalAccessLogProperties = additionalAccessLogProperties == null ? Collections.emptyMap() : Collections.unmodifiableMap(new LinkedHashMap<String, String>(additionalAccessLogProperties));
        this.messageID = -1;
        this.encodedCredentials = null;
    }

    @NotNull
    public static UnboundIDExternallyProcessedAuthenticationBindRequest decodeSASLCredentials(@NotNull ASN1OctetString saslCredentials, @Nullable Control ... controls) throws LDAPException {
        Validator.ensureNotNull(saslCredentials);
        boolean passwordBased = true;
        boolean secure = false;
        Boolean successful = null;
        String failureReason = null;
        String ipAddress = null;
        String mechanism = null;
        String authID = null;
        LinkedHashMap<String, String> logProperties = new LinkedHashMap<String, String>(StaticUtils.computeMapCapacity(10));
        try {
            block12: for (ASN1Element e : ASN1Sequence.decodeAsSequence(saslCredentials.getValue()).elements()) {
                switch (e.getType()) {
                    case -128: {
                        authID = ASN1OctetString.decodeAsOctetString(e).stringValue();
                        continue block12;
                    }
                    case -127: {
                        mechanism = ASN1OctetString.decodeAsOctetString(e).stringValue();
                        continue block12;
                    }
                    case -126: {
                        successful = ASN1Boolean.decodeAsBoolean(e).booleanValue();
                        continue block12;
                    }
                    case -125: {
                        failureReason = ASN1OctetString.decodeAsOctetString(e).stringValue();
                        continue block12;
                    }
                    case -124: {
                        passwordBased = ASN1Boolean.decodeAsBoolean(e).booleanValue();
                        continue block12;
                    }
                    case -123: {
                        secure = ASN1Boolean.decodeAsBoolean(e).booleanValue();
                        continue block12;
                    }
                    case -122: {
                        ipAddress = ASN1OctetString.decodeAsOctetString(e).stringValue();
                        continue block12;
                    }
                    case -89: {
                        for (ASN1Element propertiesElement : ASN1Sequence.decodeAsSequence(e).elements()) {
                            ASN1Element[] logPairElements = ASN1Sequence.decodeAsSequence(propertiesElement).elements();
                            String name = ASN1OctetString.decodeAsOctetString(logPairElements[0]).stringValue();
                            String value = ASN1OctetString.decodeAsOctetString(logPairElements[1]).stringValue();
                            logProperties.put(name, value);
                        }
                        continue block12;
                    }
                }
            }
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, UnboundIDDSMessages.ERR_EXTERNALLY_PROCESSED_AUTH_CANNOT_DECODE_CREDS.get(UNBOUNDID_EXTERNALLY_PROCESSED_AUTH_MECHANISM_NAME, StaticUtils.getExceptionMessage(e)), e);
        }
        if (authID == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, UnboundIDDSMessages.ERR_EXTERNALLY_PROCESSED_AUTH_NO_AUTH_ID.get(UNBOUNDID_EXTERNALLY_PROCESSED_AUTH_MECHANISM_NAME));
        }
        if (mechanism == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, UnboundIDDSMessages.ERR_EXTERNALLY_PROCESSED_AUTH_NO_MECH.get(UNBOUNDID_EXTERNALLY_PROCESSED_AUTH_MECHANISM_NAME));
        }
        if (successful == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, UnboundIDDSMessages.ERR_EXTERNALLY_PROCESSED_AUTH_NO_WAS_SUCCESSFUL.get(UNBOUNDID_EXTERNALLY_PROCESSED_AUTH_MECHANISM_NAME));
        }
        UnboundIDExternallyProcessedAuthenticationBindRequest bindRequest = new UnboundIDExternallyProcessedAuthenticationBindRequest(authID, mechanism, successful, failureReason, passwordBased, secure, ipAddress, logProperties, controls);
        bindRequest.encodedCredentials = saslCredentials;
        return bindRequest;
    }

    @NotNull
    public String getAuthenticationID() {
        return this.authenticationID;
    }

    @NotNull
    public String getExternalMechanismName() {
        return this.externalMechanismName;
    }

    public boolean externalAuthenticationWasSuccessful() {
        return this.externalAuthWasSuccessful;
    }

    @Nullable
    public String getExternalAuthenticationFailureReason() {
        return this.externalAuthFailureReason;
    }

    public boolean externalAuthenticationWasPasswordBased() {
        return this.externalAuthWasPasswordBased;
    }

    public boolean externalAuthenticationWasSecure() {
        return this.externalAuthWasSecure;
    }

    @Nullable
    public String getEndClientIPAddress() {
        return this.endClientIPAddress;
    }

    @NotNull
    public Map<String, String> getAdditionalAccessLogProperties() {
        return this.additionalAccessLogProperties;
    }

    @Override
    @NotNull
    public String getSASLMechanismName() {
        return UNBOUNDID_EXTERNALLY_PROCESSED_AUTH_MECHANISM_NAME;
    }

    @NotNull
    public ASN1OctetString getEncodedCredentials() {
        if (this.encodedCredentials == null) {
            ArrayList<ASN1Element> credElements = new ArrayList<ASN1Element>(8);
            credElements.add(new ASN1OctetString(-128, this.authenticationID));
            credElements.add(new ASN1OctetString(-127, this.externalMechanismName));
            credElements.add(new ASN1Boolean(-126, this.externalAuthWasSuccessful));
            if (this.externalAuthFailureReason != null) {
                credElements.add(new ASN1OctetString(-125, this.externalAuthFailureReason));
            }
            if (!this.externalAuthWasPasswordBased) {
                credElements.add(new ASN1Boolean(-124, false));
            }
            if (this.externalAuthWasSecure) {
                credElements.add(new ASN1Boolean(-123, true));
            }
            if (this.endClientIPAddress != null) {
                credElements.add(new ASN1OctetString(-122, this.endClientIPAddress));
            }
            if (!this.additionalAccessLogProperties.isEmpty()) {
                ArrayList<ASN1Sequence> logElements = new ArrayList<ASN1Sequence>(this.additionalAccessLogProperties.size());
                for (Map.Entry<String, String> e : this.additionalAccessLogProperties.entrySet()) {
                    logElements.add(new ASN1Sequence(new ASN1OctetString(e.getKey()), new ASN1OctetString(e.getValue())));
                }
                credElements.add(new ASN1Sequence(-89, logElements));
            }
            ASN1Sequence credSequence = new ASN1Sequence(credElements);
            this.encodedCredentials = new ASN1OctetString(credSequence.encode());
        }
        return this.encodedCredentials;
    }

    @Override
    @NotNull
    protected BindResult process(@NotNull LDAPConnection connection, int depth) throws LDAPException {
        this.messageID = InternalSDKHelper.nextMessageID(connection);
        return this.sendBindRequest(connection, "", this.getEncodedCredentials(), this.getControls(), this.getResponseTimeoutMillis(connection));
    }

    @Override
    public int getLastMessageID() {
        return this.messageID;
    }

    @Override
    @NotNull
    public UnboundIDExternallyProcessedAuthenticationBindRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public UnboundIDExternallyProcessedAuthenticationBindRequest duplicate(@Nullable Control[] controls) {
        UnboundIDExternallyProcessedAuthenticationBindRequest bindRequest = new UnboundIDExternallyProcessedAuthenticationBindRequest(this.authenticationID, this.externalMechanismName, this.externalAuthWasSuccessful, this.externalAuthFailureReason, this.externalAuthWasPasswordBased, this.externalAuthWasSecure, this.endClientIPAddress, this.additionalAccessLogProperties, controls);
        bindRequest.encodedCredentials = this.encodedCredentials;
        bindRequest.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return bindRequest;
    }

    @Override
    @NotNull
    public UnboundIDExternallyProcessedAuthenticationBindRequest getRebindRequest(@NotNull String host, int port) {
        return this.duplicate();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        Control[] controls;
        buffer.append("UnboundIDExternallyProcessedAuthenticationBindRequest(authenticationID='");
        buffer.append(this.authenticationID);
        buffer.append("', externalMechanismName='");
        buffer.append(this.externalMechanismName);
        buffer.append("', externalAuthenticationWasSuccessful=");
        buffer.append(this.externalAuthWasSuccessful);
        buffer.append('\'');
        if (this.externalAuthFailureReason != null) {
            buffer.append(", externalAuthenticationFailureReason='");
            buffer.append(this.externalAuthFailureReason);
            buffer.append('\'');
        }
        buffer.append(", externalAuthenticationWasPasswordBased=");
        buffer.append(this.externalAuthWasPasswordBased);
        buffer.append(", externalAuthenticationWasSecure=");
        buffer.append(this.externalAuthWasSecure);
        if (this.endClientIPAddress != null) {
            buffer.append(", endClientIPAddress='");
            buffer.append(this.endClientIPAddress);
            buffer.append('\'');
        }
        if (!this.additionalAccessLogProperties.isEmpty()) {
            buffer.append(", additionalAccessLogProperties={");
            Iterator<Map.Entry<String, String>> iterator2 = this.additionalAccessLogProperties.entrySet().iterator();
            while (iterator2.hasNext()) {
                Map.Entry<String, String> e = iterator2.next();
                buffer.append('\'');
                buffer.append(e.getKey());
                buffer.append("'='");
                buffer.append(e.getValue());
                buffer.append('\'');
                if (!iterator2.hasNext()) continue;
                buffer.append(", ");
            }
            buffer.append('}');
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
        ArrayList<ToCodeArgHelper> mapConstructorArgs = new ArrayList<ToCodeArgHelper>(1);
        mapConstructorArgs.add(ToCodeArgHelper.createInteger(this.additionalAccessLogProperties.size(), "Initial Capacity"));
        ToCodeHelper.generateMethodCall(lineList, indentSpaces, "LinkedHashMap<String,String>", requestID + "AdditionalAccessLogProperties", "new LinkedHashMap<String,String>", mapConstructorArgs);
        for (Map.Entry<String, String> e : this.additionalAccessLogProperties.entrySet()) {
            ArrayList<ToCodeArgHelper> putArgs = new ArrayList<ToCodeArgHelper>(2);
            putArgs.add(ToCodeArgHelper.createString(e.getKey(), "Log Property Key"));
            putArgs.add(ToCodeArgHelper.createString(e.getValue(), "Log Property Value"));
            ToCodeHelper.generateMethodCall(lineList, indentSpaces, null, null, requestID + "AdditionalAccessLogProperties.put", putArgs);
        }
        ArrayList<ToCodeArgHelper> requestConstructorArgs = new ArrayList<ToCodeArgHelper>(8);
        requestConstructorArgs.add(ToCodeArgHelper.createString(this.authenticationID, "Authentication ID"));
        requestConstructorArgs.add(ToCodeArgHelper.createString(this.externalMechanismName, "External Mechanism Name"));
        requestConstructorArgs.add(ToCodeArgHelper.createBoolean(this.externalAuthWasSuccessful, "External Authentication Was Successful"));
        requestConstructorArgs.add(ToCodeArgHelper.createString(this.externalAuthFailureReason, "External Authentication Failure Reason"));
        requestConstructorArgs.add(ToCodeArgHelper.createBoolean(this.externalAuthWasPasswordBased, "External Authentication Was Password Based"));
        requestConstructorArgs.add(ToCodeArgHelper.createBoolean(this.externalAuthWasSecure, "External Authentication Was Secure"));
        requestConstructorArgs.add(ToCodeArgHelper.createString(this.endClientIPAddress, "End Client IP Address"));
        requestConstructorArgs.add(ToCodeArgHelper.createRaw(requestID + "AdditionalAccessLogProperties", "Additional AccessLogProperties"));
        Control[] controls = this.getControls();
        if (controls.length > 0) {
            requestConstructorArgs.add(ToCodeArgHelper.createControlArray(controls, "Bind Controls"));
        }
        lineList.add("");
        ToCodeHelper.generateMethodCall(lineList, indentSpaces, "UnboundIDExternallyProcessedAuthenticationBindRequest", requestID + "Request", "new UnboundIDExternallyProcessedAuthenticationBindRequest", requestConstructorArgs);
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

