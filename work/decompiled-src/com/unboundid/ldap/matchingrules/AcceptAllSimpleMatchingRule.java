/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.matchingrules;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.matchingrules.SimpleMatchingRule;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.util.Debug;
import com.unboundid.util.Extensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@Extensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_THREADSAFE)
public abstract class AcceptAllSimpleMatchingRule
extends SimpleMatchingRule {
    private static final long serialVersionUID = -7450007924568660003L;

    @Override
    public boolean valuesMatch(@NotNull ASN1OctetString value1, @NotNull ASN1OctetString value2) {
        return this.normalize(value1).equalsIgnoreType(this.normalize(value2));
    }

    @Override
    public boolean matchesAnyValue(@NotNull ASN1OctetString assertionValue, @NotNull ASN1OctetString[] attributeValues) {
        if (assertionValue == null || attributeValues == null || attributeValues.length == 0) {
            return false;
        }
        ASN1OctetString normalizedAssertionValue = this.normalize(assertionValue);
        for (ASN1OctetString attributeValue : attributeValues) {
            if (!normalizedAssertionValue.equalsIgnoreType(this.normalize(attributeValue))) continue;
            return true;
        }
        return false;
    }

    @Override
    public boolean matchesSubstring(@NotNull ASN1OctetString value, @Nullable ASN1OctetString subInitial, @Nullable ASN1OctetString[] subAny, @Nullable ASN1OctetString subFinal) {
        try {
            return super.matchesSubstring(value, subInitial, subAny, subFinal);
        } catch (LDAPException le) {
            Debug.debugException(le);
            return false;
        }
    }

    @Override
    public int compareValues(@NotNull ASN1OctetString value1, @NotNull ASN1OctetString value2) {
        try {
            return super.compareValues(value1, value2);
        } catch (LDAPException le) {
            Debug.debugException(le);
            return 0;
        }
    }

    @Override
    @NotNull
    public abstract ASN1OctetString normalize(@NotNull ASN1OctetString var1);

    @Override
    @NotNull
    public abstract ASN1OctetString normalizeSubstring(@NotNull ASN1OctetString var1, byte var2);
}

