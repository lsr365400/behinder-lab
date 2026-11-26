/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.controls;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.controls.ControlMessages;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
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
import java.util.Map;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class OverrideSearchLimitsRequestControl
extends Control {
    @NotNull
    public static final String OVERRIDE_SEARCH_LIMITS_REQUEST_OID = "1.3.6.1.4.1.30221.2.5.56";
    private static final long serialVersionUID = 3685279915414141978L;
    @NotNull
    private final Map<String, String> properties;

    public OverrideSearchLimitsRequestControl(@NotNull String propertyName, @NotNull String propertyValue) {
        this(Collections.singletonMap(propertyName, propertyValue), false);
    }

    public OverrideSearchLimitsRequestControl(@NotNull Map<String, String> properties, boolean isCritical) {
        super(OVERRIDE_SEARCH_LIMITS_REQUEST_OID, isCritical, OverrideSearchLimitsRequestControl.encodeValue(properties));
        this.properties = Collections.unmodifiableMap(new LinkedHashMap<String, String>(properties));
    }

    public OverrideSearchLimitsRequestControl(@NotNull Control control) throws LDAPException {
        super(control);
        ASN1OctetString value = control.getValue();
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_OVERRIDE_SEARCH_LIMITS_REQUEST_NO_VALUE.get());
        }
        LinkedHashMap<String, String> propertyMap = new LinkedHashMap<String, String>(StaticUtils.computeMapCapacity(10));
        try {
            for (ASN1Element valueElement : ASN1Sequence.decodeAsSequence(value.getValue()).elements()) {
                ASN1Element[] propertyElements = ASN1Sequence.decodeAsSequence(valueElement).elements();
                String propertyName = ASN1OctetString.decodeAsOctetString(propertyElements[0]).stringValue();
                String propertyValue = ASN1OctetString.decodeAsOctetString(propertyElements[1]).stringValue();
                if (propertyName.isEmpty()) {
                    throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_OVERRIDE_SEARCH_LIMITS_REQUEST_EMPTY_PROPERTY_NAME.get());
                }
                if (propertyValue.isEmpty()) {
                    throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_OVERRIDE_SEARCH_LIMITS_REQUEST_EMPTY_PROPERTY_VALUE.get(propertyName));
                }
                if (propertyMap.containsKey(propertyName)) {
                    throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_OVERRIDE_SEARCH_LIMITS_REQUEST_DUPLICATE_PROPERTY_NAME.get(propertyName));
                }
                propertyMap.put(propertyName, propertyValue);
            }
        } catch (LDAPException e) {
            Debug.debugException(e);
            throw e;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_OVERRIDE_SEARCH_LIMITS_REQUEST_CANNOT_DECODE_VALUE.get(StaticUtils.getExceptionMessage(e)), e);
        }
        if (propertyMap.isEmpty()) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_OVERRIDE_SEARCH_LIMITS_REQUEST_CONTROL_NO_PROPERTIES.get());
        }
        this.properties = Collections.unmodifiableMap(propertyMap);
    }

    @NotNull
    static ASN1OctetString encodeValue(@NotNull Map<String, String> properties) {
        Validator.ensureTrue(properties != null && !properties.isEmpty(), "OverrideSearchLimitsRequestControl.<init>properties must not be null or empty");
        ArrayList<ASN1Sequence> propertyElements = new ArrayList<ASN1Sequence>(properties.size());
        for (Map.Entry<String, String> e : properties.entrySet()) {
            String propertyName = e.getKey();
            String propertyValue = e.getValue();
            Validator.ensureTrue(propertyName != null && !propertyName.isEmpty(), "OverrideSearchLimitsRequestControl.<init>properties keys must not be null or empty");
            Validator.ensureTrue(propertyValue != null && !propertyValue.isEmpty(), "OverrideSearchLimitsRequestControl.<init>properties values must not be null or empty");
            propertyElements.add(new ASN1Sequence(new ASN1OctetString(propertyName), new ASN1OctetString(propertyValue)));
        }
        return new ASN1OctetString(new ASN1Sequence(propertyElements).encode());
    }

    @NotNull
    public Map<String, String> getProperties() {
        return this.properties;
    }

    @Nullable
    public String getProperty(@NotNull String propertyName) {
        Validator.ensureTrue(propertyName != null && !propertyName.isEmpty(), "OverrideSearchLimitsRequestControl.getProperty.propertyName must not be null or empty.");
        return this.properties.get(propertyName);
    }

    @Nullable
    public Boolean getPropertyAsBoolean(@NotNull String propertyName, @Nullable Boolean defaultValue) {
        String propertyValue = this.getProperty(propertyName);
        if (propertyValue == null) {
            return defaultValue;
        }
        switch (StaticUtils.toLowerCase(propertyValue)) {
            case "true": 
            case "t": 
            case "yes": 
            case "y": 
            case "on": 
            case "1": {
                return Boolean.TRUE;
            }
            case "false": 
            case "f": 
            case "no": 
            case "n": 
            case "off": 
            case "0": {
                return Boolean.FALSE;
            }
        }
        return defaultValue;
    }

    @Nullable
    public Integer getPropertyAsInteger(@NotNull String propertyName, @Nullable Integer defaultValue) {
        String propertyValue = this.getProperty(propertyName);
        if (propertyValue == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(propertyValue);
        } catch (Exception e) {
            Debug.debugException(e);
            return defaultValue;
        }
    }

    @Nullable
    public Long getPropertyAsLong(@NotNull String propertyName, @Nullable Long defaultValue) {
        String propertyValue = this.getProperty(propertyName);
        if (propertyValue == null) {
            return defaultValue;
        }
        try {
            return Long.parseLong(propertyValue);
        } catch (Exception e) {
            Debug.debugException(e);
            return defaultValue;
        }
    }

    @Override
    @NotNull
    public String getControlName() {
        return ControlMessages.INFO_OVERRIDE_SEARCH_LIMITS_REQUEST_CONTROL_NAME.get();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("OverrideSearchLimitsRequestControl(oid='");
        buffer.append(this.getOID());
        buffer.append("', isCritical=");
        buffer.append(this.isCritical());
        buffer.append(", properties={");
        Iterator<Map.Entry<String, String>> iterator2 = this.properties.entrySet().iterator();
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
        buffer.append("})");
    }
}

