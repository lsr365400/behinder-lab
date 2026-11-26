/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.controls;

import com.unboundid.asn1.ASN1Boolean;
import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Long;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DecodeableControl;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.controls.ControlMessages;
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
public final class GeneratePasswordResponseControl
extends Control
implements DecodeableControl {
    @NotNull
    public static final String GENERATE_PASSWORD_RESPONSE_OID = "1.3.6.1.4.1.30221.2.5.59";
    private static final byte TYPE_SECONDS_UNTIL_EXPIRATION = -128;
    private static final long serialVersionUID = 7542512192838228238L;
    @NotNull
    private final ASN1OctetString generatedPassword;
    private final boolean mustChangePassword;
    @Nullable
    private final Long secondsUntilExpiration;

    GeneratePasswordResponseControl() {
        this.generatedPassword = null;
        this.mustChangePassword = false;
        this.secondsUntilExpiration = null;
    }

    public GeneratePasswordResponseControl(@NotNull String generatedPassword, boolean mustChangePassword, @Nullable Long secondsUntilExpiration) {
        this(new ASN1OctetString(generatedPassword), mustChangePassword, secondsUntilExpiration);
    }

    public GeneratePasswordResponseControl(@NotNull byte[] generatedPassword, boolean mustChangePassword, @Nullable Long secondsUntilExpiration) {
        this(new ASN1OctetString(generatedPassword), mustChangePassword, secondsUntilExpiration);
    }

    private GeneratePasswordResponseControl(@NotNull ASN1OctetString generatedPassword, boolean mustChangePassword, @Nullable Long secondsUntilExpiration) {
        super(GENERATE_PASSWORD_RESPONSE_OID, false, GeneratePasswordResponseControl.encodeValue(generatedPassword, mustChangePassword, secondsUntilExpiration));
        this.generatedPassword = generatedPassword;
        this.mustChangePassword = mustChangePassword;
        this.secondsUntilExpiration = secondsUntilExpiration;
    }

    public GeneratePasswordResponseControl(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) throws LDAPException {
        super(oid, isCritical, value);
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_GENERATE_PASSWORD_RESPONSE_NO_VALUE.get());
        }
        try {
            ASN1Element valElement = ASN1Element.decode(value.getValue());
            ASN1Element[] elements = ASN1Sequence.decodeAsSequence(valElement).elements();
            this.generatedPassword = ASN1OctetString.decodeAsOctetString(elements[0]);
            this.mustChangePassword = ASN1Boolean.decodeAsBoolean(elements[1]).booleanValue();
            Long secsUntilExp = null;
            block5: for (int i = 2; i < elements.length; ++i) {
                ASN1Element e = elements[i];
                switch (e.getType()) {
                    case -128: {
                        secsUntilExp = ASN1Long.decodeAsLong(e).longValue();
                        continue block5;
                    }
                }
            }
            this.secondsUntilExpiration = secsUntilExp;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_GENERATE_PASSWORD_RESPONSE_CANNOT_DECODE_VALUE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @Override
    @NotNull
    public GeneratePasswordResponseControl decodeControl(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) throws LDAPException {
        return new GeneratePasswordResponseControl(oid, isCritical, value);
    }

    @Nullable
    public static GeneratePasswordResponseControl get(@NotNull LDAPResult result) throws LDAPException {
        Control c = result.getResponseControl(GENERATE_PASSWORD_RESPONSE_OID);
        if (c == null) {
            return null;
        }
        if (c instanceof GeneratePasswordResponseControl) {
            return (GeneratePasswordResponseControl)c;
        }
        return new GeneratePasswordResponseControl(c.getOID(), c.isCritical(), c.getValue());
    }

    @NotNull
    private static ASN1OctetString encodeValue(@NotNull ASN1OctetString generatedPassword, boolean mustChangePassword, @Nullable Long secondsUntilExpiration) {
        ArrayList<ASN1Element> elements = new ArrayList<ASN1Element>(3);
        elements.add(generatedPassword);
        elements.add(mustChangePassword ? ASN1Boolean.UNIVERSAL_BOOLEAN_TRUE_ELEMENT : ASN1Boolean.UNIVERSAL_BOOLEAN_FALSE_ELEMENT);
        if (secondsUntilExpiration != null) {
            elements.add(new ASN1Long(-128, secondsUntilExpiration));
        }
        return new ASN1OctetString(new ASN1Sequence(elements).encode());
    }

    @NotNull
    public ASN1OctetString getGeneratedPassword() {
        return this.generatedPassword;
    }

    @NotNull
    public String getGeneratedPasswordString() {
        return this.generatedPassword.stringValue();
    }

    @NotNull
    public byte[] getGeneratedPasswordBytes() {
        return this.generatedPassword.getValue();
    }

    public boolean mustChangePassword() {
        return this.mustChangePassword;
    }

    @Nullable
    public Long getSecondsUntilExpiration() {
        return this.secondsUntilExpiration;
    }

    @Override
    @NotNull
    public String getControlName() {
        return ControlMessages.INFO_CONTROL_NAME_GENERATE_PASSWORD_RESPONSE.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("GeneratePasswordResponseControl(mustChangePassword=");
        buffer.append(this.mustChangePassword);
        if (this.secondsUntilExpiration != null) {
            buffer.append(", secondsUntilExpiration=");
            buffer.append(this.secondsUntilExpiration);
        }
        buffer.append(')');
    }
}

