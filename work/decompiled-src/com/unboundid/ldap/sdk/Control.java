/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1Boolean;
import com.unboundid.asn1.ASN1Buffer;
import com.unboundid.asn1.ASN1BufferSequence;
import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Exception;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.asn1.ASN1StreamReader;
import com.unboundid.asn1.ASN1StreamReaderSequence;
import com.unboundid.ldap.sdk.DecodeableControl;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPMessages;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.controls.ControlHelper;
import com.unboundid.util.Debug;
import com.unboundid.util.Extensible;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

@Extensible
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public class Control
implements Serializable {
    private static final byte CONTROLS_TYPE = -96;
    @NotNull
    private static final ConcurrentHashMap<String, DecodeableControl> decodeableControlMap = new ConcurrentHashMap(StaticUtils.computeMapCapacity(50));
    private static final long serialVersionUID = 4440956109070220054L;
    @Nullable
    private final ASN1OctetString value;
    private final boolean isCritical;
    @NotNull
    private final String oid;

    protected Control() {
        this.oid = null;
        this.isCritical = true;
        this.value = null;
    }

    protected Control(@NotNull Control control) {
        this.oid = control.oid;
        this.isCritical = control.isCritical;
        this.value = control.value;
    }

    public Control(@NotNull String oid) {
        Validator.ensureNotNull(oid);
        this.oid = oid;
        this.isCritical = false;
        this.value = null;
    }

    public Control(@NotNull String oid, boolean isCritical) {
        Validator.ensureNotNull(oid);
        this.oid = oid;
        this.isCritical = isCritical;
        this.value = null;
    }

    public Control(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) {
        Validator.ensureNotNull(oid);
        this.oid = oid;
        this.isCritical = isCritical;
        this.value = value;
    }

    @NotNull
    public final String getOID() {
        return this.oid;
    }

    public final boolean isCritical() {
        return this.isCritical;
    }

    public final boolean hasValue() {
        return this.value != null;
    }

    @Nullable
    public final ASN1OctetString getValue() {
        return this.value;
    }

    public final void writeTo(@NotNull ASN1Buffer writer) {
        ASN1BufferSequence controlSequence = writer.beginSequence();
        writer.addOctetString(this.oid);
        if (this.isCritical) {
            writer.addBoolean(true);
        }
        if (this.value != null) {
            writer.addOctetString(this.value.getValue());
        }
        controlSequence.end();
    }

    @NotNull
    public final ASN1Sequence encode() {
        ArrayList<ASN1Element> elementList = new ArrayList<ASN1Element>(3);
        elementList.add(new ASN1OctetString(this.oid));
        if (this.isCritical) {
            elementList.add(new ASN1Boolean(this.isCritical));
        }
        if (this.value != null) {
            elementList.add(new ASN1OctetString(this.value.getValue()));
        }
        return new ASN1Sequence(elementList);
    }

    @NotNull
    public static Control readFrom(@NotNull ASN1StreamReader reader) throws LDAPException {
        try {
            ASN1StreamReaderSequence controlSequence = reader.beginSequence();
            String oid = reader.readString();
            boolean isCritical = false;
            ASN1OctetString value = null;
            block7: while (controlSequence.hasMoreElements()) {
                byte type = (byte)reader.peek();
                switch (type) {
                    case 1: {
                        isCritical = reader.readBoolean();
                        continue block7;
                    }
                    case 4: {
                        value = new ASN1OctetString(reader.readBytes());
                        continue block7;
                    }
                }
                throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_CONTROL_INVALID_TYPE.get(StaticUtils.toHex(type)));
            }
            return Control.decode(oid, isCritical, value);
        } catch (LDAPException le) {
            Debug.debugException(le);
            throw le;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_CONTROL_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    public static Control decode(@NotNull ASN1Sequence controlSequence) throws LDAPException {
        ASN1OctetString value;
        boolean isCritical;
        String oid;
        block10: {
            ASN1Element[] elements;
            block11: {
                elements = controlSequence.elements();
                if (elements.length < 1 || elements.length > 3) {
                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_CONTROL_DECODE_INVALID_ELEMENT_COUNT.get(elements.length));
                }
                oid = ASN1OctetString.decodeAsOctetString(elements[0]).stringValue();
                isCritical = false;
                value = null;
                if (elements.length != 2) break block11;
                switch (elements[1].getType()) {
                    case 1: {
                        try {
                            isCritical = ASN1Boolean.decodeAsBoolean(elements[1]).booleanValue();
                            break block10;
                        } catch (ASN1Exception ae) {
                            Debug.debugException(ae);
                            throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_CONTROL_DECODE_CRITICALITY.get(StaticUtils.getExceptionMessage(ae)), ae);
                        }
                    }
                    case 4: {
                        value = ASN1OctetString.decodeAsOctetString(elements[1]);
                        break block10;
                    }
                    default: {
                        throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_CONTROL_INVALID_TYPE.get(StaticUtils.toHex(elements[1].getType())));
                    }
                }
            }
            if (elements.length == 3) {
                try {
                    isCritical = ASN1Boolean.decodeAsBoolean(elements[1]).booleanValue();
                } catch (ASN1Exception ae) {
                    Debug.debugException(ae);
                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_CONTROL_DECODE_CRITICALITY.get(StaticUtils.getExceptionMessage(ae)), ae);
                }
                value = ASN1OctetString.decodeAsOctetString(elements[2]);
            }
        }
        return Control.decode(oid, isCritical, value);
    }

    @NotNull
    public static Control decode(@NotNull String oid, boolean isCritical, @Nullable ASN1OctetString value) throws LDAPException {
        DecodeableControl decodeableControl = decodeableControlMap.get(oid);
        if (decodeableControl == null) {
            return new Control(oid, isCritical, value);
        }
        try {
            return decodeableControl.decodeControl(oid, isCritical, value);
        } catch (Exception e) {
            Debug.debugException(e);
            return new Control(oid, isCritical, value);
        }
    }

    @NotNull
    public static ASN1Sequence encodeControls(@NotNull Control[] controls) {
        ASN1Element[] controlElements = new ASN1Sequence[controls.length];
        for (int i = 0; i < controls.length; ++i) {
            controlElements[i] = controls[i].encode();
        }
        return new ASN1Sequence(-96, controlElements);
    }

    @NotNull
    public static Control[] decodeControls(@NotNull ASN1Sequence controlSequence) throws LDAPException {
        ASN1Element[] controlElements = controlSequence.elements();
        Control[] controls = new Control[controlElements.length];
        for (int i = 0; i < controlElements.length; ++i) {
            try {
                controls[i] = Control.decode(ASN1Sequence.decodeAsSequence(controlElements[i]));
                continue;
            } catch (ASN1Exception ae) {
                Debug.debugException(ae);
                throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_CONTROLS_DECODE_ELEMENT_NOT_SEQUENCE.get(StaticUtils.getExceptionMessage(ae)), ae);
            }
        }
        return controls;
    }

    public static void registerDecodeableControl(@NotNull String oid, @NotNull DecodeableControl controlInstance) {
        decodeableControlMap.put(oid, controlInstance);
    }

    public static void deregisterDecodeableControl(@NotNull String oid) {
        decodeableControlMap.remove(oid);
    }

    public final int hashCode() {
        int hashCode = this.oid.hashCode();
        if (this.isCritical) {
            ++hashCode;
        }
        if (this.value != null) {
            hashCode += this.value.hashCode();
        }
        return hashCode;
    }

    public final boolean equals(@Nullable Object o) {
        if (o == null) {
            return false;
        }
        if (o == this) {
            return true;
        }
        if (!(o instanceof Control)) {
            return false;
        }
        Control c = (Control)o;
        if (!this.oid.equals(c.oid)) {
            return false;
        }
        if (this.isCritical != c.isCritical) {
            return false;
        }
        if (this.value == null) {
            if (c.value != null) {
                return false;
            }
        } else {
            if (c.value == null) {
                return false;
            }
            if (!this.value.equals(c.value)) {
                return false;
            }
        }
        return true;
    }

    @NotNull
    public String getControlName() {
        return this.oid;
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("Control(oid=");
        buffer.append(this.oid);
        buffer.append(", isCritical=");
        buffer.append(this.isCritical);
        buffer.append(", value=");
        if (this.value == null) {
            buffer.append("{null}");
        } else {
            buffer.append("{byte[");
            buffer.append(this.value.getValue().length);
            buffer.append("]}");
        }
        buffer.append(')');
    }

    static {
        com.unboundid.ldap.sdk.controls.ControlHelper.registerDefaultResponseControls();
        com.unboundid.ldap.sdk.experimental.ControlHelper.registerDefaultResponseControls();
        ControlHelper.registerDefaultResponseControls();
    }
}

