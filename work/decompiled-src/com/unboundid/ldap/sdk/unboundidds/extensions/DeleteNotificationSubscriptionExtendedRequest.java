/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ExtendedRequest;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.extensions.ExtOpMessages;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class DeleteNotificationSubscriptionExtendedRequest
extends ExtendedRequest {
    @NotNull
    public static final String DELETE_NOTIFICATION_SUBSCRIPTION_REQUEST_OID = "1.3.6.1.4.1.30221.2.6.39";
    private static final long serialVersionUID = 914822438877247L;
    @NotNull
    private final String destinationID;
    @NotNull
    private final String managerID;
    @NotNull
    private final String subscriptionID;

    public DeleteNotificationSubscriptionExtendedRequest(@NotNull String managerID, @NotNull String destinationID, @NotNull String subscriptionID, @Nullable Control ... controls) {
        super(DELETE_NOTIFICATION_SUBSCRIPTION_REQUEST_OID, DeleteNotificationSubscriptionExtendedRequest.encodeValue(managerID, destinationID, subscriptionID), controls);
        this.managerID = managerID;
        this.destinationID = destinationID;
        this.subscriptionID = subscriptionID;
    }

    public DeleteNotificationSubscriptionExtendedRequest(@NotNull ExtendedRequest extendedRequest) throws LDAPException {
        super(extendedRequest);
        ASN1OctetString value = extendedRequest.getValue();
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_DEL_NOTIFICATION_SUB_REQ_DECODE_NO_VALUE.get());
        }
        try {
            ASN1Element[] elements = ASN1Sequence.decodeAsSequence(value.getValue()).elements();
            this.managerID = ASN1OctetString.decodeAsOctetString(elements[0]).stringValue();
            this.destinationID = ASN1OctetString.decodeAsOctetString(elements[1]).stringValue();
            this.subscriptionID = ASN1OctetString.decodeAsOctetString(elements[2]).stringValue();
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_DEL_NOTIFICATION_SUB_REQ_ERROR_DECODING_VALUE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    private static ASN1OctetString encodeValue(@NotNull String managerID, @NotNull String destinationID, @NotNull String subscriptionID) {
        Validator.ensureNotNull(managerID);
        Validator.ensureNotNull(destinationID);
        Validator.ensureNotNull(subscriptionID);
        ASN1Sequence valueSequence = new ASN1Sequence(new ASN1OctetString(managerID), new ASN1OctetString(destinationID), new ASN1OctetString(subscriptionID));
        return new ASN1OctetString(valueSequence.encode());
    }

    @NotNull
    public String getManagerID() {
        return this.managerID;
    }

    @NotNull
    public String getDestinationID() {
        return this.destinationID;
    }

    @NotNull
    public String getSubscriptionID() {
        return this.subscriptionID;
    }

    @Override
    @NotNull
    public DeleteNotificationSubscriptionExtendedRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public DeleteNotificationSubscriptionExtendedRequest duplicate(@Nullable Control[] controls) {
        DeleteNotificationSubscriptionExtendedRequest r = new DeleteNotificationSubscriptionExtendedRequest(this.managerID, this.destinationID, this.subscriptionID, controls);
        r.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return r;
    }

    @Override
    @NotNull
    public String getExtendedRequestName() {
        return ExtOpMessages.INFO_EXTENDED_REQUEST_NAME_DEL_NOTIFICATION_SUB.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("DeleteNotificationSubscriptionExtendedRequest(managerID='");
        buffer.append(this.managerID);
        buffer.append("', destinationID='");
        buffer.append(this.destinationID);
        buffer.append("', subscriptionID='");
        buffer.append(this.subscriptionID);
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
}

