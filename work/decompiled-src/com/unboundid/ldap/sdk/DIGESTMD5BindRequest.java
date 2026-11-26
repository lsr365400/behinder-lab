/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.BindResult;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DIGESTMD5BindRequestProperties;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPMessages;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.SASLBindRequest;
import com.unboundid.ldap.sdk.SASLClientBindHandler;
import com.unboundid.ldap.sdk.SASLQualityOfProtection;
import com.unboundid.ldap.sdk.ToCodeArgHelper;
import com.unboundid.ldap.sdk.ToCodeHelper;
import com.unboundid.util.Debug;
import com.unboundid.util.DebugType;
import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.NameCallback;
import javax.security.auth.callback.PasswordCallback;
import javax.security.sasl.RealmCallback;
import javax.security.sasl.RealmChoiceCallback;
import javax.security.sasl.Sasl;
import javax.security.sasl.SaslClient;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class DIGESTMD5BindRequest
extends SASLBindRequest
implements CallbackHandler {
    @NotNull
    public static final String DIGESTMD5_MECHANISM_NAME = "DIGEST-MD5";
    private static final long serialVersionUID = 867592367640540593L;
    @NotNull
    private final ASN1OctetString password;
    private int messageID = -1;
    @NotNull
    private final List<SASLQualityOfProtection> allowedQoP;
    @NotNull
    private final List<String> unhandledCallbackMessages;
    @NotNull
    private final String authenticationID;
    @Nullable
    private final String authorizationID;
    @Nullable
    private final String realm;

    public DIGESTMD5BindRequest(@NotNull String authenticationID, @NotNull String password) {
        this(authenticationID, null, new ASN1OctetString(password), null, NO_CONTROLS);
        Validator.ensureNotNull(password);
    }

    public DIGESTMD5BindRequest(@NotNull String authenticationID, @NotNull byte[] password) {
        this(authenticationID, null, new ASN1OctetString(password), null, NO_CONTROLS);
        Validator.ensureNotNull(password);
    }

    public DIGESTMD5BindRequest(@NotNull String authenticationID, @NotNull ASN1OctetString password) {
        this(authenticationID, null, password, null, NO_CONTROLS);
    }

    public DIGESTMD5BindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull String password, @Nullable String realm, @Nullable Control ... controls) {
        this(authenticationID, authorizationID, new ASN1OctetString(password), realm, controls);
        Validator.ensureNotNull(password);
    }

    public DIGESTMD5BindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull byte[] password, @Nullable String realm, @Nullable Control ... controls) {
        this(authenticationID, authorizationID, new ASN1OctetString(password), realm, controls);
        Validator.ensureNotNull(password);
    }

    public DIGESTMD5BindRequest(@NotNull String authenticationID, @Nullable String authorizationID, @NotNull ASN1OctetString password, @Nullable String realm, @Nullable Control ... controls) {
        super(controls);
        Validator.ensureNotNull(authenticationID, password);
        this.authenticationID = authenticationID;
        this.authorizationID = authorizationID;
        this.password = password;
        this.realm = realm;
        this.allowedQoP = Collections.singletonList(SASLQualityOfProtection.AUTH);
        this.unhandledCallbackMessages = new ArrayList<String>(5);
    }

    public DIGESTMD5BindRequest(@NotNull DIGESTMD5BindRequestProperties properties, @Nullable Control ... controls) {
        super(controls);
        Validator.ensureNotNull(properties);
        this.authenticationID = properties.getAuthenticationID();
        this.authorizationID = properties.getAuthorizationID();
        this.password = properties.getPassword();
        this.realm = properties.getRealm();
        this.allowedQoP = properties.getAllowedQoP();
        this.unhandledCallbackMessages = new ArrayList<String>(5);
    }

    @Override
    @NotNull
    public String getSASLMechanismName() {
        return DIGESTMD5_MECHANISM_NAME;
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

    @Nullable
    public String getRealm() {
        return this.realm;
    }

    @NotNull
    public List<SASLQualityOfProtection> getAllowedQoP() {
        return this.allowedQoP;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    protected BindResult process(@NotNull LDAPConnection connection, int depth) throws LDAPException {
        SaslClient saslClient;
        this.unhandledCallbackMessages.clear();
        HashMap<String, String> saslProperties = new HashMap<String, String>(StaticUtils.computeMapCapacity(20));
        saslProperties.put("javax.security.sasl.qop", SASLQualityOfProtection.toString(this.allowedQoP));
        saslProperties.put("javax.security.sasl.server.authentication", "false");
        try {
            String[] mechanisms = new String[]{DIGESTMD5_MECHANISM_NAME};
            saslClient = Sasl.createSaslClient(mechanisms, this.authorizationID, "ldap", connection.getConnectedAddress(), saslProperties, this);
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.LOCAL_ERROR, LDAPMessages.ERR_DIGESTMD5_CANNOT_CREATE_SASL_CLIENT.get(StaticUtils.getExceptionMessage(e)), e);
        }
        SASLClientBindHandler bindHandler = new SASLClientBindHandler(this, connection, DIGESTMD5_MECHANISM_NAME, saslClient, this.getControls(), this.getResponseTimeoutMillis(connection), this.unhandledCallbackMessages);
        try {
            BindResult bindResult = bindHandler.processSASLBind();
            return bindResult;
        } finally {
            this.messageID = bindHandler.getMessageID();
        }
    }

    @Override
    @NotNull
    public DIGESTMD5BindRequest getRebindRequest(@NotNull String host, int port) {
        DIGESTMD5BindRequestProperties properties = new DIGESTMD5BindRequestProperties(this.authenticationID, this.password);
        properties.setAuthorizationID(this.authorizationID);
        properties.setRealm(this.realm);
        properties.setAllowedQoP(this.allowedQoP);
        return new DIGESTMD5BindRequest(properties, this.getControls());
    }

    @Override
    @InternalUseOnly
    public void handle(@NotNull Callback[] callbacks) {
        block0: for (Callback callback : callbacks) {
            if (callback instanceof NameCallback) {
                ((NameCallback)callback).setName(this.authenticationID);
                continue;
            }
            if (callback instanceof PasswordCallback) {
                ((PasswordCallback)callback).setPassword(this.password.stringValue().toCharArray());
                continue;
            }
            if (callback instanceof RealmCallback) {
                RealmCallback rc = (RealmCallback)callback;
                if (this.realm == null) {
                    String defaultRealm = rc.getDefaultText();
                    if (defaultRealm == null) {
                        this.unhandledCallbackMessages.add(LDAPMessages.ERR_DIGESTMD5_REALM_REQUIRED_BUT_NONE_PROVIDED.get(String.valueOf(rc.getPrompt())));
                        continue;
                    }
                    rc.setText(defaultRealm);
                    continue;
                }
                rc.setText(this.realm);
                continue;
            }
            if (callback instanceof RealmChoiceCallback) {
                Object choices;
                RealmChoiceCallback rcc = (RealmChoiceCallback)callback;
                if (this.realm == null) {
                    choices = StaticUtils.concatenateStrings("{", " '", ",", "'", " }", rcc.getChoices());
                    this.unhandledCallbackMessages.add(LDAPMessages.ERR_DIGESTMD5_REALM_REQUIRED_BUT_NONE_PROVIDED.get(rcc.getPrompt(), choices));
                    continue;
                }
                choices = rcc.getChoices();
                for (int i = 0; i < ((String[])choices).length; ++i) {
                    if (!choices[i].equals(this.realm)) continue;
                    rcc.setSelectedIndex(i);
                    continue block0;
                }
                continue;
            }
            if (Debug.debugEnabled(DebugType.LDAP)) {
                Debug.debug(Level.WARNING, DebugType.LDAP, "Unexpected DIGEST-MD5 SASL callback of type " + callback.getClass().getName());
            }
            this.unhandledCallbackMessages.add(LDAPMessages.ERR_DIGESTMD5_UNEXPECTED_CALLBACK.get(callback.getClass().getName()));
        }
    }

    @Override
    public int getLastMessageID() {
        return this.messageID;
    }

    @Override
    @NotNull
    public DIGESTMD5BindRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public DIGESTMD5BindRequest duplicate(@Nullable Control[] controls) {
        DIGESTMD5BindRequestProperties properties = new DIGESTMD5BindRequestProperties(this.authenticationID, this.password);
        properties.setAuthorizationID(this.authorizationID);
        properties.setRealm(this.realm);
        properties.setAllowedQoP(this.allowedQoP);
        DIGESTMD5BindRequest bindRequest = new DIGESTMD5BindRequest(properties, controls);
        bindRequest.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return bindRequest;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("DIGESTMD5BindRequest(authenticationID='");
        buffer.append(this.authenticationID);
        buffer.append('\'');
        if (this.authorizationID != null) {
            buffer.append(", authorizationID='");
            buffer.append(this.authorizationID);
            buffer.append('\'');
        }
        if (this.realm != null) {
            buffer.append(", realm='");
            buffer.append(this.realm);
            buffer.append('\'');
        }
        buffer.append(", qop='");
        buffer.append(SASLQualityOfProtection.toString(this.allowedQoP));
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
        ToCodeHelper.generateMethodCall(lineList, indentSpaces, "DIGESTMD5BindRequestProperties", requestID + "RequestProperties", "new DIGESTMD5BindRequestProperties", ToCodeArgHelper.createString(this.authenticationID, "Authentication ID"), ToCodeArgHelper.createString("---redacted-password---", "Password"));
        if (this.authorizationID != null) {
            ToCodeHelper.generateMethodCall(lineList, indentSpaces, null, null, requestID + "RequestProperties.setAuthorizationID", ToCodeArgHelper.createString(this.authorizationID, null));
        }
        if (this.realm != null) {
            ToCodeHelper.generateMethodCall(lineList, indentSpaces, null, null, requestID + "RequestProperties.setRealm", ToCodeArgHelper.createString(this.realm, null));
        }
        ArrayList<String> qopValues = new ArrayList<String>(3);
        for (SASLQualityOfProtection qop : this.allowedQoP) {
            qopValues.add("SASLQualityOfProtection." + qop.name());
        }
        ToCodeHelper.generateMethodCall(lineList, indentSpaces, null, null, requestID + "RequestProperties.setAllowedQoP", ToCodeArgHelper.createRaw(qopValues, null));
        ArrayList<ToCodeArgHelper> constructorArgs = new ArrayList<ToCodeArgHelper>(2);
        constructorArgs.add(ToCodeArgHelper.createRaw(requestID + "RequestProperties", null));
        Control[] controls = this.getControls();
        if (controls.length > 0) {
            constructorArgs.add(ToCodeArgHelper.createControlArray(controls, "Bind Controls"));
        }
        ToCodeHelper.generateMethodCall(lineList, indentSpaces, "DIGESTMD5BindRequest", requestID + "Request", "new DIGESTMD5BindRequest", constructorArgs);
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

