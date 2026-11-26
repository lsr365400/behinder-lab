/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Enumerated;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.asn1.ASN1Set;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.IntermediateResponse;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.extensions.ExtOpMessages;
import com.unboundid.ldap.sdk.unboundidds.extensions.StreamProxyValuesBackendSetValue;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class StreamProxyValuesIntermediateResponse
extends IntermediateResponse {
    @NotNull
    public static final String STREAM_PROXY_VALUES_INTERMEDIATE_RESPONSE_OID = "1.3.6.1.4.1.30221.2.6.9";
    public static final int RESULT_ALL_VALUES_RETURNED = 0;
    public static final int RESULT_MORE_VALUES_TO_RETURN = 1;
    public static final int RESULT_ATTRIBUTE_NOT_INDEXED = 2;
    public static final int RESULT_PROCESSING_ERROR = 3;
    private static final byte TYPE_ATTRIBUTE_NAME = -128;
    private static final byte TYPE_RESULT = -127;
    private static final byte TYPE_DIAGNOSTIC_MESSAGE = -126;
    private static final byte TYPE_VALUES = -92;
    private static final long serialVersionUID = 6861844092877880224L;
    private final int result;
    @NotNull
    private final List<StreamProxyValuesBackendSetValue> values;
    @Nullable
    private final String attributeName;
    @Nullable
    private final String diagnosticMessage;

    public StreamProxyValuesIntermediateResponse(@Nullable String attributeName, int result, @Nullable String diagnosticMessage, @Nullable Collection<StreamProxyValuesBackendSetValue> values2, @Nullable Control ... controls) {
        super(STREAM_PROXY_VALUES_INTERMEDIATE_RESPONSE_OID, StreamProxyValuesIntermediateResponse.encodeValue(attributeName, result, diagnosticMessage, values2), controls);
        this.attributeName = attributeName;
        this.result = result;
        this.diagnosticMessage = diagnosticMessage;
        this.values = values2 == null || values2.isEmpty() ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<StreamProxyValuesBackendSetValue>(values2));
    }

    public StreamProxyValuesIntermediateResponse(@NotNull IntermediateResponse intermediateResponse) throws LDAPException {
        super(intermediateResponse);
        ASN1OctetString value = intermediateResponse.getValue();
        if (value == null) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_STREAM_PROXY_VALUES_RESPONSE_NO_VALUE.get());
        }
        int tmpResult = -1;
        String tmpAttr = null;
        String tmpMessage = null;
        ArrayList<StreamProxyValuesBackendSetValue> tmpValues = new ArrayList<StreamProxyValuesBackendSetValue>(100);
        try {
            ASN1Element[] elements;
            block9: for (ASN1Element e : elements = ASN1Element.decode(value.getValue()).decodeAsSequence().elements()) {
                switch (e.getType()) {
                    case -128: {
                        tmpAttr = e.decodeAsOctetString().stringValue();
                        continue block9;
                    }
                    case -127: {
                        tmpResult = e.decodeAsEnumerated().intValue();
                        if (tmpResult >= 0) continue block9;
                        throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_STREAM_PROXY_VALUES_RESPONSE_INVALID_RESULT.get(tmpResult));
                    }
                    case -126: {
                        tmpMessage = e.decodeAsOctetString().stringValue();
                        continue block9;
                    }
                    case -92: {
                        ASN1Element[] valueElements;
                        for (ASN1Element ve : valueElements = e.decodeAsSet().elements()) {
                            tmpValues.add(StreamProxyValuesBackendSetValue.decode(ve));
                        }
                        continue block9;
                    }
                    default: {
                        throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_STREAM_PROXY_VALUES_RESPONSE_INVALID_SEQUENCE_TYPE.get(StaticUtils.toHex(e.getType())));
                    }
                }
            }
        } catch (LDAPException le) {
            throw le;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_STREAM_PROXY_VALUES_RESPONSE_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
        if (tmpResult < 0) {
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_STREAM_PROXY_VALUES_RESPONSE_NO_RESULT.get());
        }
        this.attributeName = tmpAttr;
        this.result = tmpResult;
        this.diagnosticMessage = tmpMessage;
        this.values = Collections.unmodifiableList(tmpValues);
    }

    @NotNull
    private static ASN1OctetString encodeValue(@Nullable String attributeName, int result, @Nullable String diagnosticMessage, @Nullable Collection<StreamProxyValuesBackendSetValue> values2) {
        ArrayList<ASN1Element> elements = new ArrayList<ASN1Element>(4);
        if (attributeName != null) {
            elements.add(new ASN1OctetString(-128, attributeName));
        }
        elements.add(new ASN1Enumerated(-127, result));
        if (diagnosticMessage != null) {
            elements.add(new ASN1OctetString(-126, diagnosticMessage));
        }
        if (values2 != null && !values2.isEmpty()) {
            ArrayList<ASN1Element> valueElements = new ArrayList<ASN1Element>(values2.size());
            for (StreamProxyValuesBackendSetValue v : values2) {
                valueElements.add(v.encode());
            }
            elements.add(new ASN1Set(-92, valueElements));
        }
        return new ASN1OctetString(new ASN1Sequence(elements).encode());
    }

    @Nullable
    public String getAttributeName() {
        return this.attributeName;
    }

    public int getResult() {
        return this.result;
    }

    @Nullable
    public String getDiagnosticMessage() {
        return this.diagnosticMessage;
    }

    @NotNull
    public List<StreamProxyValuesBackendSetValue> getValues() {
        return this.values;
    }

    @Override
    @NotNull
    public String getIntermediateResponseName() {
        return ExtOpMessages.INFO_INTERMEDIATE_RESPONSE_NAME_STREAM_PROXY_VALUES.get();
    }

    @Override
    @NotNull
    public String valueToString() {
        StringBuilder buffer = new StringBuilder();
        if (this.attributeName != null) {
            buffer.append("attributeName='");
            buffer.append(this.attributeName);
            buffer.append("' ");
        }
        buffer.append("result='");
        switch (this.result) {
            case 0: {
                buffer.append("all values returned");
                break;
            }
            case 2: {
                buffer.append("attribute not indexed");
                break;
            }
            case 1: {
                buffer.append("more values to return");
                break;
            }
            case 3: {
                buffer.append("processing error");
                break;
            }
            default: {
                buffer.append(this.result);
            }
        }
        buffer.append('\'');
        if (this.diagnosticMessage != null) {
            buffer.append(" diagnosticMessage='");
            buffer.append(this.diagnosticMessage);
            buffer.append('\'');
        }
        buffer.append(" valueCount='");
        buffer.append(this.values.size());
        buffer.append('\'');
        return buffer.toString();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("StreamProxyValuesIntermediateResponse(");
        int messageID = this.getMessageID();
        if (messageID >= 0) {
            buffer.append("messageID=");
            buffer.append(messageID);
            buffer.append(", ");
        }
        if (this.attributeName != null) {
            buffer.append("attributeName='");
            buffer.append(this.attributeName);
            buffer.append("', ");
        }
        buffer.append("result=");
        buffer.append(this.result);
        if (this.diagnosticMessage != null) {
            buffer.append(", diagnosticMessage='");
            buffer.append(this.diagnosticMessage);
            buffer.append('\'');
        }
        buffer.append(", values={");
        Iterator<StreamProxyValuesBackendSetValue> iterator2 = this.values.iterator();
        while (iterator2.hasNext()) {
            iterator2.next().toString(buffer);
            if (!iterator2.hasNext()) continue;
            buffer.append(", ");
        }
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
        buffer.append("})");
    }
}

