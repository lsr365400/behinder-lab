/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.persist;

import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.persist.DefaultOIDAllocator;
import com.unboundid.ldap.sdk.persist.FilterUsage;
import com.unboundid.ldap.sdk.persist.LDAPField;
import com.unboundid.ldap.sdk.persist.LDAPObject;
import com.unboundid.ldap.sdk.persist.LDAPPersistException;
import com.unboundid.ldap.sdk.persist.OIDAllocator;
import com.unboundid.ldap.sdk.persist.ObjectEncoder;
import com.unboundid.ldap.sdk.persist.PersistMessages;
import com.unboundid.ldap.sdk.persist.PersistUtils;
import com.unboundid.ldap.sdk.schema.AttributeTypeDefinition;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class FieldInfo
implements Serializable {
    private static final long serialVersionUID = -5715642176677596417L;
    private final boolean failOnInvalidValue;
    private final boolean failOnTooManyValues;
    private final boolean includeInAdd;
    private final boolean includeInModify;
    private final boolean includeInRDN;
    private final boolean isRequiredForDecode;
    private final boolean isRequiredForEncode;
    private final boolean lazilyLoad;
    private final boolean supportsMultipleValues;
    @NotNull
    private final Class<?> containingClass;
    @NotNull
    private final Field field;
    @NotNull
    private final FilterUsage filterUsage;
    @NotNull
    private final ObjectEncoder encoder;
    @NotNull
    private final String attributeName;
    @NotNull
    private final String[] defaultDecodeValues;
    @NotNull
    private final String[] defaultEncodeValues;
    @NotNull
    private final String[] objectClasses;

    FieldInfo(@NotNull Field f, @NotNull Class<?> c) throws LDAPPersistException {
        int modifiers;
        Validator.ensureNotNull(f, c);
        this.field = f;
        f.setAccessible(true);
        LDAPField a = f.getAnnotation(LDAPField.class);
        if (a == null) {
            throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_FIELD_NOT_ANNOTATED.get(f.getName(), c.getName()));
        }
        LDAPObject o = c.getAnnotation(LDAPObject.class);
        if (o == null) {
            throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_CLASS_NOT_ANNOTATED.get(c.getName()));
        }
        this.containingClass = c;
        this.failOnInvalidValue = a.failOnInvalidValue();
        this.includeInRDN = a.inRDN();
        this.includeInAdd = this.includeInRDN || a.inAdd();
        this.includeInModify = !this.includeInRDN && a.inModify();
        this.filterUsage = a.filterUsage();
        this.lazilyLoad = a.lazilyLoad();
        this.isRequiredForDecode = a.requiredForDecode() && !this.lazilyLoad;
        this.isRequiredForEncode = this.includeInRDN || a.requiredForEncode();
        this.defaultDecodeValues = a.defaultDecodeValue();
        this.defaultEncodeValues = a.defaultEncodeValue();
        if (this.lazilyLoad) {
            if (this.defaultDecodeValues.length > 0) {
                throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_LAZY_WITH_DEFAULT_DECODE.get(f.getName(), c.getName()));
            }
            if (this.defaultEncodeValues.length > 0) {
                throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_LAZY_WITH_DEFAULT_ENCODE.get(f.getName(), c.getName()));
            }
            if (this.includeInRDN) {
                throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_LAZY_IN_RDN.get(f.getName(), c.getName()));
            }
        }
        if (Modifier.isFinal(modifiers = f.getModifiers())) {
            throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_FIELD_FINAL.get(f.getName(), c.getName()));
        }
        if (Modifier.isStatic(modifiers)) {
            throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_FIELD_STATIC.get(f.getName(), c.getName()));
        }
        try {
            this.encoder = a.encoderClass().newInstance();
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_CANNOT_GET_ENCODER.get(a.encoderClass().getName(), f.getName(), c.getName(), StaticUtils.getExceptionMessage(e)), (Throwable)e);
        }
        if (!this.encoder.supportsType(f.getGenericType())) {
            throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_ENCODER_UNSUPPORTED_TYPE.get(this.encoder.getClass().getName(), f.getName(), c.getName(), f.getGenericType()));
        }
        this.supportsMultipleValues = this.encoder.supportsMultipleValues(f);
        if (this.supportsMultipleValues) {
            this.failOnTooManyValues = false;
        } else {
            this.failOnTooManyValues = a.failOnTooManyValues();
            if (this.defaultDecodeValues.length > 1) {
                throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_UNSUPPORTED_MULTIPLE_DEFAULT_DECODE_VALUES.get(f.getName(), c.getName()));
            }
            if (this.defaultEncodeValues.length > 1) {
                throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_UNSUPPORTED_MULTIPLE_DEFAULT_ENCODE_VALUES.get(f.getName(), c.getName()));
            }
        }
        String attrName = a.attribute();
        this.attributeName = attrName == null || attrName.isEmpty() ? f.getName() : attrName;
        StringBuilder invalidReason = new StringBuilder();
        if (!PersistUtils.isValidLDAPName(this.attributeName, true, invalidReason)) {
            throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_INVALID_ATTR_NAME.get(f.getName(), c.getName(), invalidReason.toString()));
        }
        String structuralClass = o.structuralClass().isEmpty() ? StaticUtils.getUnqualifiedClassName(c) : o.structuralClass();
        String[] ocs = a.objectClass();
        this.objectClasses = ocs == null || ocs.length == 0 ? new String[]{structuralClass} : ocs;
        for (String s : this.objectClasses) {
            if (s.equalsIgnoreCase(structuralClass)) continue;
            boolean found = false;
            for (String oc : o.auxiliaryClass()) {
                if (!s.equalsIgnoreCase(oc)) continue;
                found = true;
                break;
            }
            if (found) continue;
            throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_INVALID_OC.get(f.getName(), c.getName(), s));
        }
    }

    @NotNull
    public Field getField() {
        return this.field;
    }

    @NotNull
    public Class<?> getContainingClass() {
        return this.containingClass;
    }

    public boolean failOnInvalidValue() {
        return this.failOnInvalidValue;
    }

    public boolean failOnTooManyValues() {
        return this.failOnTooManyValues;
    }

    public boolean includeInAdd() {
        return this.includeInAdd;
    }

    public boolean includeInModify() {
        return this.includeInModify;
    }

    public boolean includeInRDN() {
        return this.includeInRDN;
    }

    @NotNull
    public FilterUsage getFilterUsage() {
        return this.filterUsage;
    }

    public boolean isRequiredForDecode() {
        return this.isRequiredForDecode;
    }

    public boolean isRequiredForEncode() {
        return this.isRequiredForEncode;
    }

    public boolean lazilyLoad() {
        return this.lazilyLoad;
    }

    @NotNull
    public ObjectEncoder getEncoder() {
        return this.encoder;
    }

    @NotNull
    public String getAttributeName() {
        return this.attributeName;
    }

    @NotNull
    public String[] getDefaultDecodeValues() {
        return this.defaultDecodeValues;
    }

    @NotNull
    public String[] getDefaultEncodeValues() {
        return this.defaultEncodeValues;
    }

    @NotNull
    public String[] getObjectClasses() {
        return this.objectClasses;
    }

    public boolean supportsMultipleValues() {
        return this.supportsMultipleValues;
    }

    @NotNull
    AttributeTypeDefinition constructAttributeType() throws LDAPPersistException {
        return this.constructAttributeType(DefaultOIDAllocator.getInstance());
    }

    @NotNull
    AttributeTypeDefinition constructAttributeType(@NotNull OIDAllocator a) throws LDAPPersistException {
        return this.encoder.constructAttributeType(this.field, a);
    }

    @Nullable
    Attribute encode(@NotNull Object o, boolean ignoreRequiredFlag) throws LDAPPersistException {
        try {
            Object fieldValue = this.field.get(o);
            if (fieldValue == null) {
                if (this.defaultEncodeValues.length > 0) {
                    return new Attribute(this.attributeName, this.defaultEncodeValues);
                }
                if (this.isRequiredForEncode && !ignoreRequiredFlag) {
                    throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_MISSING_REQUIRED_VALUE.get(this.field.getName(), this.containingClass.getName()));
                }
                return null;
            }
            return this.encoder.encodeFieldValue(this.field, fieldValue, this.attributeName);
        } catch (LDAPPersistException lpe) {
            Debug.debugException(lpe);
            throw lpe;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPPersistException(PersistMessages.ERR_FIELD_INFO_CANNOT_ENCODE.get(this.field.getName(), this.containingClass.getName(), StaticUtils.getExceptionMessage(e)), (Throwable)e);
        }
    }

    boolean decode(@NotNull Object o, @NotNull Entry e, @NotNull List<String> failureReasons) {
        boolean successful;
        block9: {
            successful = true;
            Attribute a = e.getAttribute(this.attributeName);
            if (a == null || !a.hasValue()) {
                if (this.defaultDecodeValues.length > 0) {
                    a = new Attribute(this.attributeName, this.defaultDecodeValues);
                } else {
                    if (this.isRequiredForDecode) {
                        successful = false;
                        failureReasons.add(PersistMessages.ERR_FIELD_INFO_MISSING_REQUIRED_ATTRIBUTE.get(this.containingClass.getName(), e.getDN(), this.attributeName, this.field.getName()));
                    }
                    try {
                        this.encoder.setNull(this.field, o);
                    } catch (LDAPPersistException lpe) {
                        Debug.debugException(lpe);
                        successful = false;
                        failureReasons.add(lpe.getMessage());
                    }
                    return successful;
                }
            }
            if (this.failOnTooManyValues && a.size() > 1) {
                successful = false;
                failureReasons.add(PersistMessages.ERR_FIELD_INFO_FIELD_NOT_MULTIVALUED.get(a.getName(), this.field.getName(), this.containingClass.getName()));
            }
            try {
                this.encoder.decodeField(this.field, o, a);
            } catch (LDAPPersistException lpe) {
                Debug.debugException(lpe);
                if (!this.failOnInvalidValue) break block9;
                successful = false;
                failureReasons.add(lpe.getMessage());
            }
        }
        return successful;
    }
}

