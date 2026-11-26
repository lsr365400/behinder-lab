/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.experimental;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Enumerated;
import com.unboundid.asn1.ASN1Exception;
import com.unboundid.asn1.ASN1Integer;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DecodeableControl;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.experimental.DraftBeheraLDAPPasswordPolicy10ErrorType;
import com.unboundid.ldap.sdk.experimental.DraftBeheraLDAPPasswordPolicy10WarningType;
import com.unboundid.ldap.sdk.experimental.ExperimentalMessages;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.ArrayList;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class DraftBeheraLDAPPasswordPolicy10ResponseControl
extends Control
implements DecodeableControl {
    @NotNull
    public static final String PASSWORD_POLICY_RESPONSE_OID = "1.3.6.1.4.1.42.2.27.8.5.1";
    private static final byte TYPE_WARNING = -96;
    private static final byte TYPE_ERROR = -127;
    private static final byte TYPE_TIME_BEFORE_EXPIRATION = -128;
    private static final byte TYPE_GRACE_LOGINS_REMAINING = -127;
    private static final long serialVersionUID = 1835830253434331833L;
    private final int warningValue;
    @Nullable
    private final DraftBeheraLDAPPasswordPolicy10ErrorType errorType;
    @Nullable
    private final DraftBeheraLDAPPasswordPolicy10WarningType warningType;

    DraftBeheraLDAPPasswordPolicy10ResponseControl() {
        this.warningType = null;
        this.errorType = null;
        this.warningValue = -1;
    }

    public DraftBeheraLDAPPasswordPolicy10ResponseControl(@Nullable DraftBeheraLDAPPasswordPolicy10WarningType warningType, int warningValue, @Nullable DraftBeheraLDAPPasswordPolicy10ErrorType errorType) {
        this(warningType, warningValue, errorType, false);
    }

    /*
     * Unable to fully structure code
     */
    public DraftBeheraLDAPPasswordPolicy10ResponseControl(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) throws LDAPException {
        super(oid, isCritical, value);
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_PWP_RESPONSE_NO_VALUE.get());
        }
        try {
            valueElement = ASN1Element.decode(value.getValue());
            valueSequence = ASN1Sequence.decodeAsSequence(valueElement);
        } catch (ASN1Exception ae) {
            Debug.debugException(ae);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_PWP_RESPONSE_VALUE_NOT_SEQUENCE.get(new Object[]{ae}), ae);
        }
        valueElements = valueSequence.elements();
        if (valueElements.length > 2) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_PWP_RESPONSE_INVALID_ELEMENT_COUNT.get(new Object[]{valueElements.length}));
        }
        wv = -1;
        et = null;
        wt = null;
        block14: for (ASN1Element e : valueElements) {
            switch (e.getType()) {
                case -96: {
                    if (wt == null) {
                        try {
                            warningElement = ASN1Element.decode(e.getValue());
                            wv = ASN1Integer.decodeAsInteger(warningElement).intValue();
                            switch (warningElement.getType()) {
                                case -128: {
                                    wt = DraftBeheraLDAPPasswordPolicy10WarningType.TIME_BEFORE_EXPIRATION;
                                    ** break;
                                }
                                case -127: {
                                    wt = DraftBeheraLDAPPasswordPolicy10WarningType.GRACE_LOGINS_REMAINING;
                                    ** break;
                                }
                            }
                            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_PWP_RESPONSE_INVALID_WARNING_TYPE.get(new Object[]{StaticUtils.toHex(warningElement.getType())}));
lbl32:
                            // 2 sources

                            continue block14;
                        } catch (ASN1Exception ae) {
                            Debug.debugException(ae);
                            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_PWP_RESPONSE_CANNOT_DECODE_WARNING.get(new Object[]{ae}), ae);
                        }
                    }
                    throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_PWP_RESPONSE_MULTIPLE_WARNING.get());
                }
                case -127: {
                    if (et == null) {
                        try {
                            errorElement = ASN1Enumerated.decodeAsEnumerated(e);
                            et = DraftBeheraLDAPPasswordPolicy10ErrorType.valueOf(errorElement.intValue());
                            if (et != null) continue block14;
                            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_PWP_RESPONSE_INVALID_ERROR_TYPE.get(new Object[]{errorElement.intValue()}));
                        } catch (ASN1Exception ae) {
                            Debug.debugException(ae);
                            throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_PWP_RESPONSE_CANNOT_DECODE_ERROR.get(new Object[]{ae}), ae);
                        }
                    }
                    throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_PWP_RESPONSE_MULTIPLE_ERROR.get());
                }
                default: {
                    throw new LDAPException(ResultCode.DECODING_ERROR, ExperimentalMessages.ERR_PWP_RESPONSE_INVALID_TYPE.get(new Object[]{StaticUtils.toHex(e.getType())}));
                }
            }
        }
        this.warningType = wt;
        this.warningValue = wv;
        this.errorType = et;
    }

    public DraftBeheraLDAPPasswordPolicy10ResponseControl(@Nullable DraftBeheraLDAPPasswordPolicy10WarningType warningType, int warningValue, @Nullable DraftBeheraLDAPPasswordPolicy10ErrorType errorType, boolean isCritical) {
        super(PASSWORD_POLICY_RESPONSE_OID, isCritical, DraftBeheraLDAPPasswordPolicy10ResponseControl.encodeValue(warningType, warningValue, errorType));
        this.warningType = warningType;
        this.errorType = errorType;
        this.warningValue = warningType == null ? -1 : warningValue;
    }

    @Override
    @NotNull
    public DraftBeheraLDAPPasswordPolicy10ResponseControl decodeControl(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) throws LDAPException {
        return new DraftBeheraLDAPPasswordPolicy10ResponseControl(oid, isCritical, value);
    }

    @Nullable
    public static DraftBeheraLDAPPasswordPolicy10ResponseControl get(@NotNull LDAPResult result) throws LDAPException {
        Control c = result.getResponseControl(PASSWORD_POLICY_RESPONSE_OID);
        if (c == null) {
            return null;
        }
        if (c instanceof DraftBeheraLDAPPasswordPolicy10ResponseControl) {
            return (DraftBeheraLDAPPasswordPolicy10ResponseControl)c;
        }
        return new DraftBeheraLDAPPasswordPolicy10ResponseControl(c.getOID(), c.isCritical(), c.getValue());
    }

    @NotNull
    private static ASN1OctetString encodeValue(@Nullable DraftBeheraLDAPPasswordPolicy10WarningType warningType, int warningValue, @Nullable DraftBeheraLDAPPasswordPolicy10ErrorType errorType) {
        ArrayList<ASN1Element> valueElements = new ArrayList<ASN1Element>(2);
        if (warningType != null) {
            switch (warningType) {
                case TIME_BEFORE_EXPIRATION: {
                    valueElements.add(new ASN1Element(-96, new ASN1Integer(-128, warningValue).encode()));
                    break;
                }
                case GRACE_LOGINS_REMAINING: {
                    valueElements.add(new ASN1Element(-96, new ASN1Integer(-127, warningValue).encode()));
                }
            }
        }
        if (errorType != null) {
            valueElements.add(new ASN1Enumerated(-127, errorType.intValue()));
        }
        return new ASN1OctetString(new ASN1Sequence(valueElements).encode());
    }

    @Nullable
    public DraftBeheraLDAPPasswordPolicy10WarningType getWarningType() {
        return this.warningType;
    }

    public int getWarningValue() {
        return this.warningValue;
    }

    @Nullable
    public DraftBeheraLDAPPasswordPolicy10ErrorType getErrorType() {
        return this.errorType;
    }

    @Override
    @NotNull
    public String getControlName() {
        return ExperimentalMessages.INFO_CONTROL_NAME_PW_POLICY_RESPONSE.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        boolean elementAdded = false;
        buffer.append("PasswordPolicyResponseControl(");
        if (this.warningType != null) {
            buffer.append("warningType='");
            buffer.append(this.warningType.getName());
            buffer.append("', warningValue=");
            buffer.append(this.warningValue);
            elementAdded = true;
        }
        if (this.errorType != null) {
            if (elementAdded) {
                buffer.append(", ");
            }
            buffer.append("errorType='");
            buffer.append(this.errorType.getName());
            buffer.append('\'');
            elementAdded = true;
        }
        if (elementAdded) {
            buffer.append(", ");
        }
        buffer.append("isCritical=");
        buffer.append(this.isCritical());
        buffer.append(')');
    }
}

