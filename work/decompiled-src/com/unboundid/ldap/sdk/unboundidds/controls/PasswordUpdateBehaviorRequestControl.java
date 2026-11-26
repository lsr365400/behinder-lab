/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.controls;

import com.unboundid.asn1.ASN1Boolean;
import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.controls.ControlMessages;
import com.unboundid.ldap.sdk.unboundidds.controls.PasswordUpdateBehaviorRequestControlProperties;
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
public final class PasswordUpdateBehaviorRequestControl
extends Control {
    @NotNull
    public static final String PASSWORD_UPDATE_BEHAVIOR_REQUEST_OID = "1.3.6.1.4.1.30221.2.5.51";
    private static final byte TYPE_IS_SELF_CHANGE = -128;
    private static final byte TYPE_ALLOW_PRE_ENCODED_PASSWORD = -127;
    private static final byte TYPE_SKIP_PASSWORD_VALIDATION = -126;
    private static final byte TYPE_IGNORE_PASSWORD_HISTORY = -125;
    private static final byte TYPE_IGNORE_MINIMUM_PASSWORD_AGE = -124;
    private static final byte TYPE_PASSWORD_STORAGE_SCHEME = -123;
    private static final byte TYPE_MUST_CHANGE_PASSWORD = -122;
    private static final long serialVersionUID = -1915608505128236450L;
    @Nullable
    private final Boolean allowPreEncodedPassword;
    @Nullable
    private final Boolean ignoreMinimumPasswordAge;
    @Nullable
    private final Boolean ignorePasswordHistory;
    @Nullable
    private final Boolean isSelfChange;
    @Nullable
    private final Boolean mustChangePassword;
    @Nullable
    private final Boolean skipPasswordValidation;
    @Nullable
    private final String passwordStorageScheme;

    public PasswordUpdateBehaviorRequestControl(@NotNull PasswordUpdateBehaviorRequestControlProperties properties, boolean isCritical) {
        super(PASSWORD_UPDATE_BEHAVIOR_REQUEST_OID, isCritical, PasswordUpdateBehaviorRequestControl.encodeValue(properties));
        this.isSelfChange = properties.getIsSelfChange();
        this.allowPreEncodedPassword = properties.getAllowPreEncodedPassword();
        this.skipPasswordValidation = properties.getSkipPasswordValidation();
        this.ignorePasswordHistory = properties.getIgnorePasswordHistory();
        this.ignoreMinimumPasswordAge = properties.getIgnoreMinimumPasswordAge();
        this.passwordStorageScheme = properties.getPasswordStorageScheme();
        this.mustChangePassword = properties.getMustChangePassword();
    }

    public PasswordUpdateBehaviorRequestControl(@NotNull Control control) throws LDAPException {
        super(control);
        ASN1OctetString value = control.getValue();
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_PW_UPDATE_BEHAVIOR_REQ_DECODE_NO_VALUE.get());
        }
        try {
            Boolean allowPreEncoded = null;
            Boolean ignoreAge = null;
            Boolean ignoreHistory = null;
            Boolean mustChange = null;
            Boolean selfChange = null;
            Boolean skipValidation = null;
            String scheme = null;
            block11: for (ASN1Element e : ASN1Sequence.decodeAsSequence(value.getValue()).elements()) {
                switch (e.getType()) {
                    case -128: {
                        selfChange = ASN1Boolean.decodeAsBoolean(e).booleanValue();
                        continue block11;
                    }
                    case -127: {
                        allowPreEncoded = ASN1Boolean.decodeAsBoolean(e).booleanValue();
                        continue block11;
                    }
                    case -126: {
                        skipValidation = ASN1Boolean.decodeAsBoolean(e).booleanValue();
                        continue block11;
                    }
                    case -125: {
                        ignoreHistory = ASN1Boolean.decodeAsBoolean(e).booleanValue();
                        continue block11;
                    }
                    case -124: {
                        ignoreAge = ASN1Boolean.decodeAsBoolean(e).booleanValue();
                        continue block11;
                    }
                    case -123: {
                        scheme = ASN1OctetString.decodeAsOctetString(e).stringValue();
                        continue block11;
                    }
                    case -122: {
                        mustChange = ASN1Boolean.decodeAsBoolean(e).booleanValue();
                        continue block11;
                    }
                    default: {
                        throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_PW_UPDATE_BEHAVIOR_REQ_DECODE_UNRECOGNIZED_ELEMENT_TYPE.get(StaticUtils.toHex(e.getType())));
                    }
                }
            }
            this.isSelfChange = selfChange;
            this.allowPreEncodedPassword = allowPreEncoded;
            this.skipPasswordValidation = skipValidation;
            this.ignorePasswordHistory = ignoreHistory;
            this.ignoreMinimumPasswordAge = ignoreAge;
            this.passwordStorageScheme = scheme;
            this.mustChangePassword = mustChange;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_PW_UPDATE_BEHAVIOR_REQ_DECODE_ERROR.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    private static ASN1OctetString encodeValue(@NotNull PasswordUpdateBehaviorRequestControlProperties properties) {
        ArrayList<ASN1Element> elements = new ArrayList<ASN1Element>(6);
        if (properties.getIsSelfChange() != null) {
            elements.add(new ASN1Boolean(-128, properties.getIsSelfChange()));
        }
        if (properties.getAllowPreEncodedPassword() != null) {
            elements.add(new ASN1Boolean(-127, properties.getAllowPreEncodedPassword()));
        }
        if (properties.getSkipPasswordValidation() != null) {
            elements.add(new ASN1Boolean(-126, properties.getSkipPasswordValidation()));
        }
        if (properties.getIgnorePasswordHistory() != null) {
            elements.add(new ASN1Boolean(-125, properties.getIgnorePasswordHistory()));
        }
        if (properties.getIgnoreMinimumPasswordAge() != null) {
            elements.add(new ASN1Boolean(-124, properties.getIgnoreMinimumPasswordAge()));
        }
        if (properties.getPasswordStorageScheme() != null) {
            elements.add(new ASN1OctetString(-123, properties.getPasswordStorageScheme()));
        }
        if (properties.getMustChangePassword() != null) {
            elements.add(new ASN1Boolean(-122, properties.getMustChangePassword()));
        }
        return new ASN1OctetString(new ASN1Sequence(elements).encode());
    }

    @Nullable
    public Boolean getIsSelfChange() {
        return this.isSelfChange;
    }

    @Nullable
    public Boolean getAllowPreEncodedPassword() {
        return this.allowPreEncodedPassword;
    }

    @Nullable
    public Boolean getSkipPasswordValidation() {
        return this.skipPasswordValidation;
    }

    @Nullable
    public Boolean getIgnorePasswordHistory() {
        return this.ignorePasswordHistory;
    }

    @Nullable
    public Boolean getIgnoreMinimumPasswordAge() {
        return this.ignoreMinimumPasswordAge;
    }

    @Nullable
    public String getPasswordStorageScheme() {
        return this.passwordStorageScheme;
    }

    @Nullable
    public Boolean getMustChangePassword() {
        return this.mustChangePassword;
    }

    @Override
    @NotNull
    public String getControlName() {
        return ControlMessages.INFO_PW_UPDATE_BEHAVIOR_REQ_CONTROL_NAME.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("PasswordUpdateBehaviorRequestControl(oid='");
        buffer.append(PASSWORD_UPDATE_BEHAVIOR_REQUEST_OID);
        buffer.append("', isCritical=");
        buffer.append(this.isCritical());
        buffer.append(", properties=");
        new PasswordUpdateBehaviorRequestControlProperties(this).toString(buffer);
        buffer.append(')');
    }
}

