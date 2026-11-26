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
import java.util.ArrayList;
import java.util.List;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class EXTERNALBindRequest
extends SASLBindRequest {
    @NotNull
    public static final String EXTERNAL_MECHANISM_NAME = "EXTERNAL";
    private static final long serialVersionUID = 7520760039662616663L;
    private int messageID = -1;
    @Nullable
    private final String authzID;

    public EXTERNALBindRequest() {
        this((String)null, StaticUtils.NO_CONTROLS);
    }

    public EXTERNALBindRequest(@Nullable String authzID) {
        this(authzID, StaticUtils.NO_CONTROLS);
    }

    public EXTERNALBindRequest(@Nullable Control ... controls) {
        this((String)null, controls);
    }

    public EXTERNALBindRequest(@Nullable String authzID, @Nullable Control ... controls) {
        super(controls);
        this.authzID = authzID;
    }

    @Nullable
    public String getAuthorizationID() {
        return this.authzID;
    }

    @Override
    @NotNull
    public String getSASLMechanismName() {
        return EXTERNAL_MECHANISM_NAME;
    }

    @Override
    @NotNull
    protected BindResult process(@NotNull LDAPConnection connection, int depth) throws LDAPException {
        this.messageID = connection.nextMessageID();
        ASN1OctetString creds = this.authzID == null ? null : new ASN1OctetString(this.authzID);
        return this.sendBindRequest(connection, "", creds, this.getControls(), this.getResponseTimeoutMillis(connection));
    }

    @Override
    @NotNull
    public EXTERNALBindRequest getRebindRequest(@NotNull String host, int port) {
        return new EXTERNALBindRequest(this.authzID, this.getControls());
    }

    @Override
    public int getLastMessageID() {
        return this.messageID;
    }

    @Override
    @NotNull
    public EXTERNALBindRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public EXTERNALBindRequest duplicate(@Nullable Control[] controls) {
        EXTERNALBindRequest bindRequest = new EXTERNALBindRequest(this.authzID, controls);
        bindRequest.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return bindRequest;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        Control[] controls;
        buffer.append("EXTERNALBindRequest(");
        boolean added = false;
        if (this.authzID != null) {
            buffer.append("authzID='");
            buffer.append(this.authzID);
            buffer.append('\'');
            added = true;
        }
        if ((controls = this.getControls()).length > 0) {
            if (added) {
                buffer.append(", ");
            }
            buffer.append("controls={");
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
        Control[] controls;
        ArrayList<ToCodeArgHelper> constructorArgs = new ArrayList<ToCodeArgHelper>(2);
        if (this.authzID != null) {
            constructorArgs.add(ToCodeArgHelper.createString(this.authzID, "Authorization ID"));
        }
        if ((controls = this.getControls()).length > 0) {
            constructorArgs.add(ToCodeArgHelper.createControlArray(controls, "Bind Controls"));
        }
        ToCodeHelper.generateMethodCall(lineList, indentSpaces, "EXTERNALBindRequest", requestID + "Request", "new EXTERNALBindRequest", constructorArgs);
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

