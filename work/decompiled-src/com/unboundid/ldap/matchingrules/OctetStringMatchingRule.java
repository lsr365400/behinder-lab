/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.matchingrules;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.matchingrules.AcceptAllSimpleMatchingRule;
import com.unboundid.util.NotNull;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class OctetStringMatchingRule
extends AcceptAllSimpleMatchingRule {
    @NotNull
    private static final OctetStringMatchingRule INSTANCE = new OctetStringMatchingRule();
    @NotNull
    public static final String EQUALITY_RULE_NAME = "octetStringMatch";
    @NotNull
    static final String LOWER_EQUALITY_RULE_NAME = StaticUtils.toLowerCase("octetStringMatch");
    @NotNull
    public static final String EQUALITY_RULE_OID = "2.5.13.17";
    @NotNull
    public static final String ORDERING_RULE_NAME = "octetStringOrderingMatch";
    @NotNull
    static final String LOWER_ORDERING_RULE_NAME = StaticUtils.toLowerCase("octetStringOrderingMatch");
    @NotNull
    public static final String ORDERING_RULE_OID = "2.5.13.18";
    @NotNull
    public static final String SUBSTRING_RULE_NAME = "octetStringSubstringsMatch";
    @NotNull
    static final String LOWER_SUBSTRING_RULE_NAME = StaticUtils.toLowerCase("octetStringSubstringsMatch");
    @NotNull
    public static final String SUBSTRING_RULE_OID = "2.5.13.19";
    private static final long serialVersionUID = -5655018388491186342L;

    @NotNull
    public static OctetStringMatchingRule getInstance() {
        return INSTANCE;
    }

    @Override
    @NotNull
    public String getEqualityMatchingRuleName() {
        return EQUALITY_RULE_NAME;
    }

    @Override
    @NotNull
    public String getEqualityMatchingRuleOID() {
        return EQUALITY_RULE_OID;
    }

    @Override
    @NotNull
    public String getOrderingMatchingRuleName() {
        return ORDERING_RULE_NAME;
    }

    @Override
    @NotNull
    public String getOrderingMatchingRuleOID() {
        return ORDERING_RULE_OID;
    }

    @Override
    @NotNull
    public String getSubstringMatchingRuleName() {
        return SUBSTRING_RULE_NAME;
    }

    @Override
    @NotNull
    public String getSubstringMatchingRuleOID() {
        return SUBSTRING_RULE_OID;
    }

    @Override
    @NotNull
    public ASN1OctetString normalize(@NotNull ASN1OctetString value) {
        return value;
    }

    @Override
    @NotNull
    public ASN1OctetString normalizeSubstring(@NotNull ASN1OctetString value, byte substringType) {
        return value;
    }
}

