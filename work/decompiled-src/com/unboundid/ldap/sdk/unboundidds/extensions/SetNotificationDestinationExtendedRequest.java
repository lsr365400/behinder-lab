/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Enumerated;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ExtendedRequest;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.extensions.ExtOpMessages;
import com.unboundid.ldap.sdk.unboundidds.extensions.SetNotificationDestinationChangeType;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class SetNotificationDestinationExtendedRequest
extends ExtendedRequest {
    @NotNull
    public static final String SET_NOTIFICATION_DESTINATION_REQUEST_OID = "1.3.6.1.4.1.30221.2.6.36";
    private static final byte BER_TYPE_CHANGE_TYPE = -128;
    private static final long serialVersionUID = 8651862605802389433L;
    @NotNull
    private final List<ASN1OctetString> destinationDetails;
    @NotNull
    private final SetNotificationDestinationChangeType changeType;
    @NotNull
    private final String destinationID;
    @NotNull
    private final String managerID;

    public SetNotificationDestinationExtendedRequest(@NotNull String managerID, @NotNull String destinationID, @NotNull ASN1OctetString ... destinationDetails) {
        this(managerID, destinationID, StaticUtils.toList(destinationDetails), SetNotificationDestinationChangeType.REPLACE, new Control[0]);
    }

    public SetNotificationDestinationExtendedRequest(@NotNull String managerID, @NotNull String destinationID, @NotNull Collection<ASN1OctetString> destinationDetails, @Nullable Control ... controls) {
        this(managerID, destinationID, destinationDetails, SetNotificationDestinationChangeType.REPLACE, controls);
    }

    public SetNotificationDestinationExtendedRequest(@NotNull String managerID, @NotNull String destinationID, @NotNull Collection<ASN1OctetString> destinationDetails, @Nullable SetNotificationDestinationChangeType changeType, @Nullable Control ... controls) {
        super(SET_NOTIFICATION_DESTINATION_REQUEST_OID, SetNotificationDestinationExtendedRequest.encodeValue(managerID, destinationID, destinationDetails, changeType), controls);
        this.managerID = managerID;
        this.destinationID = destinationID;
        this.destinationDetails = Collections.unmodifiableList(new ArrayList<ASN1OctetString>(destinationDetails));
        this.changeType = changeType == null ? SetNotificationDestinationChangeType.REPLACE : changeType;
    }

    public SetNotificationDestinationExtendedRequest(@NotNull ExtendedRequest extendedRequest) throws LDAPException {
        super(extendedRequest);
        ASN1OctetString value = extendedRequest.getValue();
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_SET_NOTIFICATION_DEST_REQ_DECODE_NO_VALUE.get());
        }
        try {
            ASN1Element[] elements = ASN1Sequence.decodeAsSequence(value.getValue()).elements();
            this.managerID = ASN1OctetString.decodeAsOctetString(elements[0]).stringValue();
            this.destinationID = ASN1OctetString.decodeAsOctetString(elements[1]).stringValue();
            ASN1Element[] detailElements = ASN1Sequence.decodeAsSequence(elements[2]).elements();
            ArrayList<ASN1OctetString> detailList = new ArrayList<ASN1OctetString>(detailElements.length);
            for (ASN1Element e : detailElements) {
                detailList.add(ASN1OctetString.decodeAsOctetString(e));
            }
            this.destinationDetails = Collections.unmodifiableList(detailList);
            SetNotificationDestinationChangeType ct = SetNotificationDestinationChangeType.REPLACE;
            block7: for (int i = 3; i < elements.length; ++i) {
                ASN1Element e = elements[i];
                switch (e.getType()) {
                    case -128: {
                        int ctIntValue = ASN1Enumerated.decodeAsEnumerated(e).intValue();
                        ct = SetNotificationDestinationChangeType.valueOf(ctIntValue);
                        if (ct != null) continue block7;
                        throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_SET_NOTIFICATION_DEST_REQ_INVALID_CT.get(ctIntValue));
                    }
                    default: {
                        throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_SET_NOTIFICATION_DEST_REQ_INVALID_ELEMENT_TYPE.get(StaticUtils.toHex(e.getType())));
                    }
                }
            }
            this.changeType = ct;
        } catch (LDAPException le) {
            Debug.debugException(le);
            throw le;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_SET_NOTIFICATION_DEST_REQ_ERROR_DECODING_VALUE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    private static ASN1OctetString encodeValue(@NotNull String managerID, @NotNull String destinationID, @NotNull Collection<ASN1OctetString> destinationDetails, @Nullable SetNotificationDestinationChangeType changeType) {
        Validator.ensureNotNull(managerID);
        Validator.ensureNotNull(destinationID);
        Validator.ensureNotNull(destinationDetails);
        Validator.ensureFalse(destinationDetails.isEmpty());
        ArrayList<ASN1Element> elements = new ArrayList<ASN1Element>(4);
        elements.add(new ASN1OctetString(managerID));
        elements.add(new ASN1OctetString(destinationID));
        elements.add(new ASN1Sequence(new ArrayList<ASN1OctetString>(destinationDetails)));
        if (changeType != null && changeType != SetNotificationDestinationChangeType.REPLACE) {
            elements.add(new ASN1Enumerated(-128, changeType.intValue()));
        }
        return new ASN1OctetString(new ASN1Sequence(elements).encode());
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
    public List<ASN1OctetString> getDestinationDetails() {
        return this.destinationDetails;
    }

    @NotNull
    public SetNotificationDestinationChangeType getChangeType() {
        return this.changeType;
    }

    @Override
    @NotNull
    public SetNotificationDestinationExtendedRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public SetNotificationDestinationExtendedRequest duplicate(@Nullable Control[] controls) {
        SetNotificationDestinationExtendedRequest r = new SetNotificationDestinationExtendedRequest(this.managerID, this.destinationID, this.destinationDetails, this.changeType, controls);
        r.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return r;
    }

    @Override
    @NotNull
    public String getExtendedRequestName() {
        return ExtOpMessages.INFO_EXTENDED_REQUEST_NAME_SET_NOTIFICATION_DEST.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("SetNotificationDestinationExtendedRequest(managerID='");
        buffer.append(this.managerID);
        buffer.append("', destinationID='");
        buffer.append(this.destinationID);
        buffer.append("', destinationDetails=ASN1OctetString[");
        buffer.append(this.destinationDetails.size());
        buffer.append("], changeType=");
        buffer.append(this.changeType.name());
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

