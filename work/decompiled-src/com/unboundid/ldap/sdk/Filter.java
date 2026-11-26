/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1Boolean;
import com.unboundid.asn1.ASN1Buffer;
import com.unboundid.asn1.ASN1BufferSequence;
import com.unboundid.asn1.ASN1BufferSet;
import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Exception;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.asn1.ASN1Set;
import com.unboundid.asn1.ASN1StreamReader;
import com.unboundid.asn1.ASN1StreamReaderSequence;
import com.unboundid.asn1.ASN1StreamReaderSet;
import com.unboundid.ldap.matchingrules.CaseIgnoreStringMatchingRule;
import com.unboundid.ldap.matchingrules.MatchingRule;
import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPMessages;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.schema.Schema;
import com.unboundid.ldap.sdk.unboundidds.jsonfilter.JSONObjectFilter;
import com.unboundid.util.ByteStringBuffer;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import com.unboundid.util.json.JSONObject;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeMap;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class Filter
implements Serializable {
    public static final byte FILTER_TYPE_AND = -96;
    public static final byte FILTER_TYPE_OR = -95;
    public static final byte FILTER_TYPE_NOT = -94;
    public static final byte FILTER_TYPE_EQUALITY = -93;
    public static final byte FILTER_TYPE_SUBSTRING = -92;
    public static final byte FILTER_TYPE_GREATER_OR_EQUAL = -91;
    public static final byte FILTER_TYPE_LESS_OR_EQUAL = -90;
    public static final byte FILTER_TYPE_PRESENCE = -121;
    public static final byte FILTER_TYPE_APPROXIMATE_MATCH = -88;
    public static final byte FILTER_TYPE_EXTENSIBLE_MATCH = -87;
    private static final byte SUBSTRING_TYPE_SUBINITIAL = -128;
    private static final byte SUBSTRING_TYPE_SUBANY = -127;
    private static final byte SUBSTRING_TYPE_SUBFINAL = -126;
    private static final byte EXTENSIBLE_TYPE_MATCHING_RULE_ID = -127;
    private static final byte EXTENSIBLE_TYPE_ATTRIBUTE_NAME = -126;
    private static final byte EXTENSIBLE_TYPE_MATCH_VALUE = -125;
    private static final byte EXTENSIBLE_TYPE_DN_ATTRIBUTES = -124;
    @NotNull
    private static final Filter[] NO_FILTERS = new Filter[0];
    @NotNull
    private static final ASN1OctetString[] NO_SUB_ANY = new ASN1OctetString[0];
    private static final long serialVersionUID = -2734184402804691970L;
    @Nullable
    private final ASN1OctetString assertionValue;
    @Nullable
    private final ASN1OctetString subFinal;
    @Nullable
    private final ASN1OctetString subInitial;
    @NotNull
    private final ASN1OctetString[] subAny;
    private final boolean dnAttributes;
    @Nullable
    private final Filter notComp;
    @NotNull
    private final Filter[] filterComps;
    private final byte filterType;
    @Nullable
    private final String attrName;
    @Nullable
    private volatile String filterString;
    @Nullable
    private final String matchingRuleID;
    @Nullable
    private volatile String normalizedString;

    private Filter(@Nullable String filterString, byte filterType, @NotNull Filter[] filterComps, @Nullable Filter notComp, @Nullable String attrName, @Nullable ASN1OctetString assertionValue, @Nullable ASN1OctetString subInitial, @NotNull ASN1OctetString[] subAny, @Nullable ASN1OctetString subFinal, @Nullable String matchingRuleID, boolean dnAttributes) {
        this.filterString = filterString;
        this.filterType = filterType;
        this.filterComps = filterComps;
        this.notComp = notComp;
        this.attrName = attrName;
        this.assertionValue = assertionValue;
        this.subInitial = subInitial;
        this.subAny = subAny;
        this.subFinal = subFinal;
        this.matchingRuleID = matchingRuleID;
        this.dnAttributes = dnAttributes;
    }

    @NotNull
    public static Filter createANDFilter(@NotNull Filter ... andComponents) {
        Validator.ensureNotNull(andComponents);
        return new Filter(null, -96, andComponents, null, null, null, null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createANDFilter(@NotNull List<Filter> andComponents) {
        Validator.ensureNotNull(andComponents);
        return new Filter(null, -96, andComponents.toArray(new Filter[andComponents.size()]), null, null, null, null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createANDFilter(@NotNull Collection<Filter> andComponents) {
        Validator.ensureNotNull(andComponents);
        return new Filter(null, -96, andComponents.toArray(new Filter[andComponents.size()]), null, null, null, null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createORFilter(@NotNull Filter ... orComponents) {
        Validator.ensureNotNull(orComponents);
        return new Filter(null, -95, orComponents, null, null, null, null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createORFilter(@NotNull List<Filter> orComponents) {
        Validator.ensureNotNull(orComponents);
        return new Filter(null, -95, orComponents.toArray(new Filter[orComponents.size()]), null, null, null, null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createORFilter(@NotNull Collection<Filter> orComponents) {
        Validator.ensureNotNull(orComponents);
        return new Filter(null, -95, orComponents.toArray(new Filter[orComponents.size()]), null, null, null, null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createNOTFilter(@NotNull Filter notComponent) {
        Validator.ensureNotNull(notComponent);
        return new Filter(null, -94, NO_FILTERS, notComponent, null, null, null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createEqualityFilter(@NotNull String attributeName, @NotNull String assertionValue) {
        Validator.ensureNotNull(attributeName, assertionValue);
        return new Filter(null, -93, NO_FILTERS, null, attributeName, new ASN1OctetString(assertionValue), null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createEqualityFilter(@NotNull String attributeName, @NotNull byte[] assertionValue) {
        Validator.ensureNotNull(attributeName, assertionValue);
        return new Filter(null, -93, NO_FILTERS, null, attributeName, new ASN1OctetString(assertionValue), null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    static Filter createEqualityFilter(@NotNull String attributeName, @NotNull ASN1OctetString assertionValue) {
        Validator.ensureNotNull(attributeName, assertionValue);
        return new Filter(null, -93, NO_FILTERS, null, attributeName, assertionValue, null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createSubstringFilter(@NotNull String attributeName, @Nullable String subInitial, @Nullable String[] subAny, @Nullable String subFinal) {
        ASN1OctetString[] subAnyArray;
        Validator.ensureNotNull(attributeName);
        Validator.ensureTrue(subInitial != null || subAny != null && subAny.length > 0 || subFinal != null);
        ASN1OctetString subInitialOS = subInitial == null ? null : new ASN1OctetString(subInitial);
        if (subAny == null) {
            subAnyArray = NO_SUB_ANY;
        } else {
            subAnyArray = new ASN1OctetString[subAny.length];
            for (int i = 0; i < subAny.length; ++i) {
                subAnyArray[i] = new ASN1OctetString(subAny[i]);
            }
        }
        ASN1OctetString subFinalOS = subFinal == null ? null : new ASN1OctetString(subFinal);
        return new Filter(null, -92, NO_FILTERS, null, attributeName, null, subInitialOS, subAnyArray, subFinalOS, null, false);
    }

    @NotNull
    public static Filter createSubstringFilter(@NotNull String attributeName, @Nullable byte[] subInitial, @Nullable byte[][] subAny, @Nullable byte[] subFinal) {
        ASN1OctetString[] subAnyArray;
        Validator.ensureNotNull(attributeName);
        Validator.ensureTrue(subInitial != null || subAny != null && subAny.length > 0 || subFinal != null);
        ASN1OctetString subInitialOS = subInitial == null ? null : new ASN1OctetString(subInitial);
        if (subAny == null) {
            subAnyArray = NO_SUB_ANY;
        } else {
            subAnyArray = new ASN1OctetString[subAny.length];
            for (int i = 0; i < subAny.length; ++i) {
                subAnyArray[i] = new ASN1OctetString(subAny[i]);
            }
        }
        ASN1OctetString subFinalOS = subFinal == null ? null : new ASN1OctetString(subFinal);
        return new Filter(null, -92, NO_FILTERS, null, attributeName, null, subInitialOS, subAnyArray, subFinalOS, null, false);
    }

    @NotNull
    static Filter createSubstringFilter(@NotNull String attributeName, @Nullable ASN1OctetString subInitial, @Nullable ASN1OctetString[] subAny, @Nullable ASN1OctetString subFinal) {
        Validator.ensureNotNull(attributeName);
        Validator.ensureTrue(subInitial != null || subAny != null && subAny.length > 0 || subFinal != null);
        if (subAny == null) {
            return new Filter(null, -92, NO_FILTERS, null, attributeName, null, subInitial, NO_SUB_ANY, subFinal, null, false);
        }
        return new Filter(null, -92, NO_FILTERS, null, attributeName, null, subInitial, subAny, subFinal, null, false);
    }

    @NotNull
    public static Filter createSubInitialFilter(@NotNull String attributeName, @NotNull String subInitial) {
        return Filter.createSubstringFilter(attributeName, subInitial, null, null);
    }

    @NotNull
    public static Filter createSubInitialFilter(@NotNull String attributeName, @NotNull byte[] subInitial) {
        return Filter.createSubstringFilter(attributeName, subInitial, (byte[][])null, null);
    }

    @NotNull
    public static Filter createSubAnyFilter(@NotNull String attributeName, @NotNull String ... subAny) {
        return Filter.createSubstringFilter(attributeName, null, subAny, null);
    }

    @NotNull
    public static Filter createSubAnyFilter(@NotNull String attributeName, @NotNull byte[] ... subAny) {
        return Filter.createSubstringFilter(attributeName, null, subAny, null);
    }

    @NotNull
    public static Filter createSubFinalFilter(@NotNull String attributeName, @NotNull String subFinal) {
        return Filter.createSubstringFilter(attributeName, null, null, subFinal);
    }

    @NotNull
    public static Filter createSubFinalFilter(@NotNull String attributeName, @NotNull byte[] subFinal) {
        return Filter.createSubstringFilter(attributeName, null, (byte[][])null, subFinal);
    }

    @NotNull
    public static Filter createGreaterOrEqualFilter(@NotNull String attributeName, @NotNull String assertionValue) {
        Validator.ensureNotNull(attributeName, assertionValue);
        return new Filter(null, -91, NO_FILTERS, null, attributeName, new ASN1OctetString(assertionValue), null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createGreaterOrEqualFilter(@NotNull String attributeName, @NotNull byte[] assertionValue) {
        Validator.ensureNotNull(attributeName, assertionValue);
        return new Filter(null, -91, NO_FILTERS, null, attributeName, new ASN1OctetString(assertionValue), null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    static Filter createGreaterOrEqualFilter(@NotNull String attributeName, @NotNull ASN1OctetString assertionValue) {
        Validator.ensureNotNull(attributeName, assertionValue);
        return new Filter(null, -91, NO_FILTERS, null, attributeName, assertionValue, null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createLessOrEqualFilter(@NotNull String attributeName, @NotNull String assertionValue) {
        Validator.ensureNotNull(attributeName, assertionValue);
        return new Filter(null, -90, NO_FILTERS, null, attributeName, new ASN1OctetString(assertionValue), null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createLessOrEqualFilter(@NotNull String attributeName, @NotNull byte[] assertionValue) {
        Validator.ensureNotNull(attributeName, assertionValue);
        return new Filter(null, -90, NO_FILTERS, null, attributeName, new ASN1OctetString(assertionValue), null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    static Filter createLessOrEqualFilter(@NotNull String attributeName, @NotNull ASN1OctetString assertionValue) {
        Validator.ensureNotNull(attributeName, assertionValue);
        return new Filter(null, -90, NO_FILTERS, null, attributeName, assertionValue, null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createPresenceFilter(@NotNull String attributeName) {
        Validator.ensureNotNull(attributeName);
        return new Filter(null, -121, NO_FILTERS, null, attributeName, null, null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createApproximateMatchFilter(@NotNull String attributeName, @NotNull String assertionValue) {
        Validator.ensureNotNull(attributeName, assertionValue);
        return new Filter(null, -88, NO_FILTERS, null, attributeName, new ASN1OctetString(assertionValue), null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createApproximateMatchFilter(@NotNull String attributeName, @NotNull byte[] assertionValue) {
        Validator.ensureNotNull(attributeName, assertionValue);
        return new Filter(null, -88, NO_FILTERS, null, attributeName, new ASN1OctetString(assertionValue), null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    static Filter createApproximateMatchFilter(@NotNull String attributeName, @NotNull ASN1OctetString assertionValue) {
        Validator.ensureNotNull(attributeName, assertionValue);
        return new Filter(null, -88, NO_FILTERS, null, attributeName, assertionValue, null, NO_SUB_ANY, null, null, false);
    }

    @NotNull
    public static Filter createExtensibleMatchFilter(@Nullable String attributeName, @Nullable String matchingRuleID, boolean dnAttributes, @NotNull String assertionValue) {
        Validator.ensureNotNull(assertionValue);
        Validator.ensureFalse(attributeName == null && matchingRuleID == null);
        return new Filter(null, -87, NO_FILTERS, null, attributeName, new ASN1OctetString(assertionValue), null, NO_SUB_ANY, null, matchingRuleID, dnAttributes);
    }

    @NotNull
    public static Filter createExtensibleMatchFilter(@Nullable String attributeName, @Nullable String matchingRuleID, boolean dnAttributes, @NotNull byte[] assertionValue) {
        Validator.ensureNotNull(assertionValue);
        Validator.ensureFalse(attributeName == null && matchingRuleID == null);
        return new Filter(null, -87, NO_FILTERS, null, attributeName, new ASN1OctetString(assertionValue), null, NO_SUB_ANY, null, matchingRuleID, dnAttributes);
    }

    @NotNull
    static Filter createExtensibleMatchFilter(@Nullable String attributeName, @Nullable String matchingRuleID, boolean dnAttributes, @NotNull ASN1OctetString assertionValue) {
        Validator.ensureNotNull(assertionValue);
        Validator.ensureFalse(attributeName == null && matchingRuleID == null);
        return new Filter(null, -87, NO_FILTERS, null, attributeName, assertionValue, null, NO_SUB_ANY, null, matchingRuleID, dnAttributes);
    }

    @NotNull
    public static Filter create(@NotNull String filterString) throws LDAPException {
        Validator.ensureNotNull(filterString);
        return Filter.create(filterString, 0, filterString.length() - 1, 0);
    }

    /*
     * WARNING - void declaration
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @NotNull
    private static Filter create(@NotNull String filterString, int startPos, int endPos, int depth) throws LDAPException {
        void var8_22;
        boolean dnAttributes;
        String matchingRuleID;
        ASN1OctetString subFinal;
        ASN1OctetString[] subAny;
        ASN1OctetString subInitial;
        String attrName;
        Filter notComp;
        Filter[] filterComps;
        int filterType;
        if (depth > 100) {
            throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_TOO_DEEP.get(filterString));
        }
        if (startPos >= endPos) {
            throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_TOO_SHORT.get(filterString));
        }
        int l = startPos;
        int r = endPos;
        if (filterString.charAt(l) == '(') {
            if (filterString.charAt(r) != ')') throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_OPEN_WITHOUT_CLOSE.get(filterString, l, r));
            ++l;
            --r;
        } else if (l != 0) {
            throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_MISSING_PARENTHESES.get(filterString, filterString.substring(l, r + 1)));
        }
        switch (filterString.charAt(l)) {
            case '&': {
                filterType = -96;
                filterComps = Filter.parseFilterComps(filterString, l + 1, r, depth + 1);
                notComp = null;
                attrName = null;
                Object var8_10 = null;
                subInitial = null;
                subAny = NO_SUB_ANY;
                subFinal = null;
                matchingRuleID = null;
                dnAttributes = false;
                break;
            }
            case '|': {
                filterType = -95;
                filterComps = Filter.parseFilterComps(filterString, l + 1, r, depth + 1);
                notComp = null;
                attrName = null;
                Object var8_11 = null;
                subInitial = null;
                subAny = NO_SUB_ANY;
                subFinal = null;
                matchingRuleID = null;
                dnAttributes = false;
                break;
            }
            case '!': {
                filterType = -94;
                filterComps = NO_FILTERS;
                notComp = Filter.create(filterString, l + 1, r, depth + 1);
                attrName = null;
                Object var8_12 = null;
                subInitial = null;
                subAny = NO_SUB_ANY;
                subFinal = null;
                matchingRuleID = null;
                dnAttributes = false;
                break;
            }
            case '(': {
                throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_UNEXPECTED_OPEN_PAREN.get(filterString, l));
            }
            case ':': {
                String s;
                filterType = -87;
                filterComps = NO_FILTERS;
                notComp = null;
                attrName = null;
                subInitial = null;
                subAny = NO_SUB_ANY;
                subFinal = null;
                int dnMRIDStart = ++l;
                while (l <= r && filterString.charAt(l) != ':') {
                    ++l;
                }
                if (l > r) {
                    throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_NO_COLON_AFTER_MRID.get(filterString, startPos));
                }
                if (l == dnMRIDStart) {
                    throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_EMPTY_MRID.get(filterString, startPos));
                }
                if ((s = filterString.substring(dnMRIDStart, l++)).equalsIgnoreCase("dn")) {
                    dnAttributes = true;
                    int mrIDStart = l;
                    while (l < r && filterString.charAt(l) != ':') {
                        ++l;
                    }
                    if (l >= r) {
                        throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_NO_COLON_AFTER_MRID.get(filterString, startPos));
                    }
                    matchingRuleID = filterString.substring(mrIDStart, l);
                    if (matchingRuleID.isEmpty()) {
                        throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_EMPTY_MRID.get(filterString, startPos));
                    }
                    if (++l > r || filterString.charAt(l) != '=') {
                        throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_UNEXPECTED_CHAR_AFTER_MRID.get(filterString, startPos, Character.valueOf(filterString.charAt(l))));
                    }
                } else {
                    matchingRuleID = s;
                    dnAttributes = false;
                    if (l > r || filterString.charAt(l) != '=') {
                        throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_NO_EQUAL_AFTER_MRID.get(filterString, startPos));
                    }
                }
                ByteStringBuffer valueBuffer = new ByteStringBuffer(r - ++l + 1);
                while (l <= r) {
                    char c = filterString.charAt(l);
                    if (c == '\\') {
                        ++l;
                        l = Filter.readEscapedHexString(filterString, l, valueBuffer);
                        continue;
                    }
                    if (c == '(') {
                        throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_UNEXPECTED_OPEN_PAREN.get(filterString, l));
                    }
                    if (c == ')') {
                        throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_UNEXPECTED_CLOSE_PAREN.get(filterString, l));
                    }
                    valueBuffer.append(c);
                    ++l;
                }
                ASN1OctetString aSN1OctetString = new ASN1OctetString(valueBuffer.toByteArray());
                break;
            }
            default: {
                char c;
                filterComps = NO_FILTERS;
                notComp = null;
                int attrStartPos = l;
                int attrEndPos = -1;
                int tempFilterType = 0;
                boolean filterTypeKnown = false;
                boolean equalFound = false;
                block30: while (l <= r) {
                    c = filterString.charAt(l++);
                    switch (c) {
                        case ':': {
                            tempFilterType = -87;
                            filterTypeKnown = true;
                            attrEndPos = l - 1;
                            break block30;
                        }
                        case '>': {
                            tempFilterType = -91;
                            filterTypeKnown = true;
                            attrEndPos = l - 1;
                            if (l > r) throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_END_AFTER_GT.get(filterString, startPos));
                            if (filterString.charAt(l++) == '=') break block30;
                            throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_UNEXPECTED_CHAR_AFTER_GT.get(filterString, startPos, Character.valueOf(filterString.charAt(l - 1))));
                        }
                        case '<': {
                            tempFilterType = -90;
                            filterTypeKnown = true;
                            attrEndPos = l - 1;
                            if (l > r) throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_END_AFTER_LT.get(filterString, startPos));
                            if (filterString.charAt(l++) == '=') break block30;
                            throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_UNEXPECTED_CHAR_AFTER_LT.get(filterString, startPos, Character.valueOf(filterString.charAt(l - 1))));
                        }
                        case '~': {
                            tempFilterType = -88;
                            filterTypeKnown = true;
                            attrEndPos = l - 1;
                            if (l > r) throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_END_AFTER_TILDE.get(filterString, startPos));
                            if (filterString.charAt(l++) == '=') break block30;
                            throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_UNEXPECTED_CHAR_AFTER_TILDE.get(filterString, startPos, Character.valueOf(filterString.charAt(l - 1))));
                        }
                        case '=': {
                            attrEndPos = l - 1;
                            equalFound = true;
                            break block30;
                        }
                        default: {
                            continue block30;
                        }
                    }
                }
                if (attrEndPos <= attrStartPos) {
                    if (!equalFound) throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_NO_EQUAL_SIGN.get(filterString, startPos));
                    throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_EMPTY_ATTR_NAME.get(filterString, startPos));
                }
                attrName = filterString.substring(attrStartPos, attrEndPos);
                if (filterTypeKnown && tempFilterType == -87) {
                    if (l > r) {
                        throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_NO_EQUAL_SIGN.get(filterString, startPos));
                    }
                    if ((c = filterString.charAt(l++)) == '=') {
                        matchingRuleID = null;
                        dnAttributes = false;
                    } else {
                        equalFound = false;
                        int substrStartPos = l - 1;
                        while (l <= r) {
                            if (filterString.charAt(l++) != '=') continue;
                            equalFound = true;
                            break;
                        }
                        if (!equalFound) {
                            throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_NO_EQUAL_SIGN.get(filterString, startPos));
                        }
                        String substr = filterString.substring(substrStartPos, l - 1);
                        String lowerSubstr = StaticUtils.toLowerCase(substr);
                        if (!substr.endsWith(":")) {
                            throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_CANNOT_PARSE_MRID.get(filterString, startPos));
                        }
                        if (lowerSubstr.equals("dn:")) {
                            matchingRuleID = null;
                            dnAttributes = true;
                        } else if (lowerSubstr.startsWith("dn:")) {
                            matchingRuleID = substr.substring(3, substr.length() - 1);
                            if (matchingRuleID.isEmpty()) {
                                throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_EMPTY_MRID.get(filterString, startPos));
                            }
                            dnAttributes = true;
                        } else {
                            matchingRuleID = substr.substring(0, substr.length() - 1);
                            dnAttributes = false;
                            if (matchingRuleID.isEmpty()) {
                                throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_EMPTY_MRID.get(filterString, startPos));
                            }
                        }
                    }
                } else {
                    matchingRuleID = null;
                    dnAttributes = false;
                }
                if (l > r) {
                    ASN1OctetString aSN1OctetString = new ASN1OctetString();
                    if (!filterTypeKnown) {
                        tempFilterType = -93;
                    }
                    subInitial = null;
                    subAny = NO_SUB_ANY;
                    subFinal = null;
                } else if (l == r) {
                    if (filterTypeKnown) {
                        switch (filterString.charAt(l)) {
                            case '(': 
                            case ')': 
                            case '*': 
                            case '\\': {
                                throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_UNEXPECTED_CHAR_IN_AV.get(filterString, startPos, Character.valueOf(filterString.charAt(l))));
                            }
                        }
                        ASN1OctetString aSN1OctetString = new ASN1OctetString(filterString.substring(l, l + 1));
                    } else {
                        c = filterString.charAt(l);
                        switch (c) {
                            case '*': {
                                tempFilterType = -121;
                                Object var8_16 = null;
                                break;
                            }
                            case '(': 
                            case ')': 
                            case '\\': {
                                throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_UNEXPECTED_CHAR_IN_AV.get(filterString, startPos, Character.valueOf(filterString.charAt(l))));
                            }
                            default: {
                                tempFilterType = -93;
                                ASN1OctetString aSN1OctetString = new ASN1OctetString(filterString.substring(l, l + 1));
                            }
                        }
                    }
                    subInitial = null;
                    subAny = NO_SUB_ANY;
                    subFinal = null;
                } else {
                    if (!filterTypeKnown) {
                        tempFilterType = -93;
                    }
                    int valueStartPos = l;
                    ASN1OctetString tempSubInitial = null;
                    ASN1OctetString tempSubFinal = null;
                    ArrayList<ASN1OctetString> subAnyList = new ArrayList<ASN1OctetString>(1);
                    ByteStringBuffer buffer = new ByteStringBuffer(r - l + 1);
                    block32: while (l <= r) {
                        char c2;
                        char c3 = filterString.charAt(l++);
                        switch (c3) {
                            case '*': {
                                if (filterTypeKnown) {
                                    throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_UNEXPECTED_ASTERISK.get(filterString, startPos));
                                }
                                if (l - 1 != valueStartPos) {
                                    if (tempFilterType == -92) {
                                        if (buffer.length() == 0) {
                                            throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_UNEXPECTED_DOUBLE_ASTERISK.get(filterString, startPos));
                                        }
                                        subAnyList.add(new ASN1OctetString(buffer.toByteArray()));
                                        buffer = new ByteStringBuffer(r - l + 1);
                                    } else {
                                        tempSubInitial = new ASN1OctetString(buffer.toByteArray());
                                        buffer = new ByteStringBuffer(r - l + 1);
                                    }
                                }
                                tempFilterType = -92;
                                continue block32;
                            }
                            case '\\': {
                                l = Filter.readEscapedHexString(filterString, l, buffer);
                                continue block32;
                            }
                            case '(': {
                                throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_UNEXPECTED_OPEN_PAREN.get(filterString, l));
                            }
                            case ')': {
                                throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_UNEXPECTED_CLOSE_PAREN.get(filterString, l));
                            }
                        }
                        if (Character.isHighSurrogate(c3) && l <= r && Character.isLowSurrogate(c2 = filterString.charAt(l))) {
                            ++l;
                            int codePoint = Character.toCodePoint(c3, c2);
                            buffer.append(new String(new int[]{codePoint}, 0, 1));
                            continue;
                        }
                        buffer.append(c3);
                    }
                    if (tempFilterType == -92 && !buffer.isEmpty()) {
                        tempSubFinal = new ASN1OctetString(buffer.toByteArray());
                    }
                    subInitial = tempSubInitial;
                    subAny = subAnyList.toArray(new ASN1OctetString[subAnyList.size()]);
                    subFinal = tempSubFinal;
                    if (tempFilterType == -92) {
                        Object var8_19 = null;
                    } else {
                        ASN1OctetString aSN1OctetString = new ASN1OctetString(buffer.toByteArray());
                    }
                }
                filterType = tempFilterType;
            }
        }
        if (startPos != 0) return new Filter(filterString.substring(startPos, endPos + 1), (byte)filterType, filterComps, notComp, attrName, (ASN1OctetString)var8_22, subInitial, subAny, subFinal, matchingRuleID, dnAttributes);
        return new Filter(filterString, (byte)filterType, filterComps, notComp, attrName, (ASN1OctetString)var8_22, subInitial, subAny, subFinal, matchingRuleID, dnAttributes);
    }

    @NotNull
    private static Filter[] parseFilterComps(@NotNull String filterString, int startPos, int endPos, int depth) throws LDAPException {
        if (startPos > endPos) {
            return NO_FILTERS;
        }
        if (filterString.charAt(startPos) != '(') {
            throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_EXPECTED_OPEN_PAREN.get(filterString, startPos));
        }
        if (filterString.charAt(endPos) != ')') {
            throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_EXPECTED_CLOSE_PAREN.get(filterString, startPos));
        }
        ArrayList<Filter> filterList = new ArrayList<Filter>(5);
        int filterStartPos = startPos;
        int pos = startPos;
        int numOpen = 0;
        while (pos <= endPos) {
            char c;
            if ((c = filterString.charAt(pos++)) == '(') {
                ++numOpen;
                continue;
            }
            if (c != ')' || --numOpen != 0) continue;
            filterList.add(Filter.create(filterString, filterStartPos, pos - 1, depth));
            filterStartPos = pos;
        }
        if (numOpen != 0) {
            throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_MISMATCHED_PARENS.get(filterString, startPos, endPos));
        }
        return filterList.toArray(new Filter[filterList.size()]);
    }

    private static int readEscapedHexString(@NotNull String filterString, int startPos, @NotNull ByteStringBuffer buffer) throws LDAPException {
        byte b;
        switch (filterString.charAt(startPos)) {
            case '0': {
                b = 0;
                break;
            }
            case '1': {
                b = 16;
                break;
            }
            case '2': {
                b = 32;
                break;
            }
            case '3': {
                b = 48;
                break;
            }
            case '4': {
                b = 64;
                break;
            }
            case '5': {
                b = 80;
                break;
            }
            case '6': {
                b = 96;
                break;
            }
            case '7': {
                b = 112;
                break;
            }
            case '8': {
                b = -128;
                break;
            }
            case '9': {
                b = -112;
                break;
            }
            case 'A': 
            case 'a': {
                b = -96;
                break;
            }
            case 'B': 
            case 'b': {
                b = -80;
                break;
            }
            case 'C': 
            case 'c': {
                b = -64;
                break;
            }
            case 'D': 
            case 'd': {
                b = -48;
                break;
            }
            case 'E': 
            case 'e': {
                b = -32;
                break;
            }
            case 'F': 
            case 'f': {
                b = -16;
                break;
            }
            default: {
                throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_INVALID_HEX_CHAR.get(filterString, Character.valueOf(filterString.charAt(startPos)), startPos));
            }
        }
        switch (filterString.charAt(startPos + 1)) {
            case '0': {
                buffer.append(b);
                break;
            }
            case '1': {
                buffer.append((byte)(b | 1));
                break;
            }
            case '2': {
                buffer.append((byte)(b | 2));
                break;
            }
            case '3': {
                buffer.append((byte)(b | 3));
                break;
            }
            case '4': {
                buffer.append((byte)(b | 4));
                break;
            }
            case '5': {
                buffer.append((byte)(b | 5));
                break;
            }
            case '6': {
                buffer.append((byte)(b | 6));
                break;
            }
            case '7': {
                buffer.append((byte)(b | 7));
                break;
            }
            case '8': {
                buffer.append((byte)(b | 8));
                break;
            }
            case '9': {
                buffer.append((byte)(b | 9));
                break;
            }
            case 'A': 
            case 'a': {
                buffer.append((byte)(b | 0xA));
                break;
            }
            case 'B': 
            case 'b': {
                buffer.append((byte)(b | 0xB));
                break;
            }
            case 'C': 
            case 'c': {
                buffer.append((byte)(b | 0xC));
                break;
            }
            case 'D': 
            case 'd': {
                buffer.append((byte)(b | 0xD));
                break;
            }
            case 'E': 
            case 'e': {
                buffer.append((byte)(b | 0xE));
                break;
            }
            case 'F': 
            case 'f': {
                buffer.append((byte)(b | 0xF));
                break;
            }
            default: {
                throw new LDAPException(ResultCode.FILTER_ERROR, LDAPMessages.ERR_FILTER_INVALID_HEX_CHAR.get(filterString, Character.valueOf(filterString.charAt(startPos + 1)), startPos + 1));
            }
        }
        return startPos + 2;
    }

    public void writeTo(@NotNull ASN1Buffer buffer) {
        switch (this.filterType) {
            case -96: 
            case -95: {
                ASN1BufferSet compSet = buffer.beginSet(this.filterType);
                for (Filter f : this.filterComps) {
                    f.writeTo(buffer);
                }
                compSet.end();
                break;
            }
            case -94: {
                buffer.addElement(new ASN1Element(this.filterType, this.notComp.encode().encode()));
                break;
            }
            case -93: 
            case -91: 
            case -90: 
            case -88: {
                ASN1BufferSequence avaSequence = buffer.beginSequence(this.filterType);
                buffer.addOctetString(this.attrName);
                buffer.addElement(this.assertionValue);
                avaSequence.end();
                break;
            }
            case -92: {
                ASN1BufferSequence subFilterSequence = buffer.beginSequence(this.filterType);
                buffer.addOctetString(this.attrName);
                ASN1BufferSequence valueSequence = buffer.beginSequence();
                if (this.subInitial != null) {
                    buffer.addOctetString((byte)-128, this.subInitial.getValue());
                }
                for (ASN1OctetString s : this.subAny) {
                    buffer.addOctetString((byte)-127, s.getValue());
                }
                if (this.subFinal != null) {
                    buffer.addOctetString((byte)-126, this.subFinal.getValue());
                }
                valueSequence.end();
                subFilterSequence.end();
                break;
            }
            case -121: {
                buffer.addOctetString(this.filterType, this.attrName);
                break;
            }
            case -87: {
                ASN1BufferSequence mrSequence = buffer.beginSequence(this.filterType);
                if (this.matchingRuleID != null) {
                    buffer.addOctetString((byte)-127, this.matchingRuleID);
                }
                if (this.attrName != null) {
                    buffer.addOctetString((byte)-126, this.attrName);
                }
                buffer.addOctetString((byte)-125, this.assertionValue.getValue());
                if (this.dnAttributes) {
                    buffer.addBoolean((byte)-124, true);
                }
                mrSequence.end();
            }
        }
    }

    @NotNull
    public ASN1Element encode() {
        switch (this.filterType) {
            case -96: 
            case -95: {
                ASN1Element[] filterElements = new ASN1Element[this.filterComps.length];
                for (int i = 0; i < this.filterComps.length; ++i) {
                    filterElements[i] = this.filterComps[i].encode();
                }
                return new ASN1Set(this.filterType, filterElements);
            }
            case -94: {
                return new ASN1Element(this.filterType, this.notComp.encode().encode());
            }
            case -93: 
            case -91: 
            case -90: 
            case -88: {
                ASN1Element[] attrValueAssertionElements = new ASN1OctetString[]{new ASN1OctetString(this.attrName), this.assertionValue};
                return new ASN1Sequence(this.filterType, attrValueAssertionElements);
            }
            case -92: {
                ArrayList<ASN1OctetString> subList = new ArrayList<ASN1OctetString>(2 + this.subAny.length);
                if (this.subInitial != null) {
                    subList.add(new ASN1OctetString(-128, this.subInitial.getValue()));
                }
                for (ASN1OctetString subAnyElement : this.subAny) {
                    subList.add(new ASN1OctetString(-127, ((ASN1Element)subAnyElement).getValue()));
                }
                if (this.subFinal != null) {
                    subList.add(new ASN1OctetString(-126, this.subFinal.getValue()));
                }
                ASN1Element[] subFilterElements = new ASN1Element[]{new ASN1OctetString(this.attrName), new ASN1Sequence(subList)};
                return new ASN1Sequence(this.filterType, subFilterElements);
            }
            case -121: {
                return new ASN1OctetString(this.filterType, this.attrName);
            }
            case -87: {
                ArrayList<ASN1Element> emElementList = new ArrayList<ASN1Element>(4);
                if (this.matchingRuleID != null) {
                    emElementList.add(new ASN1OctetString(-127, this.matchingRuleID));
                }
                if (this.attrName != null) {
                    emElementList.add(new ASN1OctetString(-126, this.attrName));
                }
                emElementList.add(new ASN1OctetString(-125, this.assertionValue.getValue()));
                if (this.dnAttributes) {
                    emElementList.add(new ASN1Boolean(-124, true));
                }
                return new ASN1Sequence(this.filterType, emElementList);
            }
        }
        throw new AssertionError((Object)LDAPMessages.ERR_FILTER_INVALID_TYPE.get(StaticUtils.toHex(this.filterType)));
    }

    @NotNull
    public static Filter readFrom(@NotNull ASN1StreamReader reader) throws LDAPException {
        try {
            boolean dnAttributes;
            String matchingRuleID;
            ASN1OctetString subFinal;
            ASN1OctetString[] subAny;
            ASN1OctetString subInitial;
            ASN1OctetString assertionValue;
            String attrName;
            Filter notComp;
            Filter[] filterComps;
            byte filterType = (byte)reader.peek();
            switch (filterType) {
                case -96: 
                case -95: {
                    ArrayList<Filter> comps = new ArrayList<Filter>(5);
                    ASN1StreamReaderSet elementSet = reader.beginSet();
                    while (elementSet.hasMoreElements()) {
                        comps.add(Filter.readFrom(reader));
                    }
                    filterComps = new Filter[comps.size()];
                    comps.toArray(filterComps);
                    notComp = null;
                    attrName = null;
                    assertionValue = null;
                    subInitial = null;
                    subAny = NO_SUB_ANY;
                    subFinal = null;
                    matchingRuleID = null;
                    dnAttributes = false;
                    break;
                }
                case -94: {
                    ASN1Element notFilterElement;
                    try {
                        ASN1Element e = reader.readElement();
                        notFilterElement = ASN1Element.decode(e.getValue());
                    } catch (ASN1Exception ae) {
                        Debug.debugException(ae);
                        throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_CANNOT_DECODE_NOT_COMP.get(StaticUtils.getExceptionMessage(ae)), ae);
                    }
                    notComp = Filter.decode(notFilterElement);
                    filterComps = NO_FILTERS;
                    attrName = null;
                    assertionValue = null;
                    subInitial = null;
                    subAny = NO_SUB_ANY;
                    subFinal = null;
                    matchingRuleID = null;
                    dnAttributes = false;
                    break;
                }
                case -93: 
                case -91: 
                case -90: 
                case -88: {
                    reader.beginSequence();
                    attrName = reader.readString();
                    assertionValue = new ASN1OctetString(reader.readBytes());
                    filterComps = NO_FILTERS;
                    notComp = null;
                    subInitial = null;
                    subAny = NO_SUB_ANY;
                    subFinal = null;
                    matchingRuleID = null;
                    dnAttributes = false;
                    break;
                }
                case -92: {
                    reader.beginSequence();
                    attrName = reader.readString();
                    ASN1OctetString tempSubInitial = null;
                    ASN1OctetString tempSubFinal = null;
                    ArrayList<ASN1OctetString> subAnyList = new ArrayList<ASN1OctetString>(1);
                    ASN1StreamReaderSequence subSequence = reader.beginSequence();
                    block25: while (subSequence.hasMoreElements()) {
                        byte type = (byte)reader.peek();
                        ASN1OctetString s = new ASN1OctetString(type, reader.readBytes());
                        switch (type) {
                            case -128: {
                                tempSubInitial = s;
                                continue block25;
                            }
                            case -127: {
                                subAnyList.add(s);
                                continue block25;
                            }
                            case -126: {
                                tempSubFinal = s;
                                continue block25;
                            }
                        }
                        throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_INVALID_SUBSTR_TYPE.get(StaticUtils.toHex(type)));
                    }
                    subInitial = tempSubInitial;
                    subFinal = tempSubFinal;
                    subAny = new ASN1OctetString[subAnyList.size()];
                    subAnyList.toArray(subAny);
                    filterComps = NO_FILTERS;
                    notComp = null;
                    assertionValue = null;
                    matchingRuleID = null;
                    dnAttributes = false;
                    break;
                }
                case -121: {
                    attrName = reader.readString();
                    filterComps = NO_FILTERS;
                    notComp = null;
                    assertionValue = null;
                    subInitial = null;
                    subAny = NO_SUB_ANY;
                    subFinal = null;
                    matchingRuleID = null;
                    dnAttributes = false;
                    break;
                }
                case -87: {
                    String tempAttrName = null;
                    ASN1OctetString tempAssertionValue = null;
                    String tempMatchingRuleID = null;
                    boolean tempDNAttributes = false;
                    ASN1StreamReaderSequence emSequence = reader.beginSequence();
                    block26: while (emSequence.hasMoreElements()) {
                        byte type = (byte)reader.peek();
                        switch (type) {
                            case -126: {
                                tempAttrName = reader.readString();
                                continue block26;
                            }
                            case -127: {
                                tempMatchingRuleID = reader.readString();
                                continue block26;
                            }
                            case -125: {
                                tempAssertionValue = new ASN1OctetString(type, reader.readBytes());
                                continue block26;
                            }
                            case -124: {
                                tempDNAttributes = reader.readBoolean();
                                continue block26;
                            }
                        }
                        throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_EXTMATCH_INVALID_TYPE.get(StaticUtils.toHex(type)));
                    }
                    if (tempAttrName == null && tempMatchingRuleID == null) {
                        throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_EXTMATCH_NO_ATTR_OR_MRID.get());
                    }
                    if (tempAssertionValue == null) {
                        throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_EXTMATCH_NO_VALUE.get());
                    }
                    attrName = tempAttrName;
                    assertionValue = tempAssertionValue;
                    matchingRuleID = tempMatchingRuleID;
                    dnAttributes = tempDNAttributes;
                    filterComps = NO_FILTERS;
                    notComp = null;
                    subInitial = null;
                    subAny = NO_SUB_ANY;
                    subFinal = null;
                    break;
                }
                default: {
                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_ELEMENT_INVALID_TYPE.get(StaticUtils.toHex(filterType)));
                }
            }
            return new Filter(null, filterType, filterComps, notComp, attrName, assertionValue, subInitial, subAny, subFinal, matchingRuleID, dnAttributes);
        } catch (LDAPException le) {
            Debug.debugException(le);
            throw le;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_CANNOT_DECODE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    public static Filter decode(@NotNull ASN1Element filterElement) throws LDAPException {
        Filter[] filterComps;
        boolean dnAttributes;
        String matchingRuleID;
        ASN1OctetString subFinal;
        ASN1OctetString[] subAny;
        ASN1OctetString subInitial;
        ASN1OctetString assertionValue;
        String attrName;
        Filter notComp;
        byte filterType = filterElement.getType();
        switch (filterType) {
            case -96: 
            case -95: {
                ASN1Set compSet;
                notComp = null;
                attrName = null;
                assertionValue = null;
                subInitial = null;
                subAny = NO_SUB_ANY;
                subFinal = null;
                matchingRuleID = null;
                dnAttributes = false;
                try {
                    compSet = ASN1Set.decodeAsSet(filterElement);
                } catch (ASN1Exception ae) {
                    Debug.debugException(ae);
                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_CANNOT_DECODE_COMPS.get(StaticUtils.getExceptionMessage(ae)), ae);
                }
                ASN1Element[] compElements = compSet.elements();
                filterComps = new Filter[compElements.length];
                for (int i = 0; i < compElements.length; ++i) {
                    filterComps[i] = Filter.decode(compElements[i]);
                }
                break;
            }
            case -94: {
                ASN1Element notFilterElement;
                filterComps = NO_FILTERS;
                attrName = null;
                assertionValue = null;
                subInitial = null;
                subAny = NO_SUB_ANY;
                subFinal = null;
                matchingRuleID = null;
                dnAttributes = false;
                try {
                    notFilterElement = ASN1Element.decode(filterElement.getValue());
                } catch (ASN1Exception ae) {
                    Debug.debugException(ae);
                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_CANNOT_DECODE_NOT_COMP.get(StaticUtils.getExceptionMessage(ae)), ae);
                }
                notComp = Filter.decode(notFilterElement);
                break;
            }
            case -93: 
            case -91: 
            case -90: 
            case -88: {
                ASN1Sequence avaSequence;
                filterComps = NO_FILTERS;
                notComp = null;
                subInitial = null;
                subAny = NO_SUB_ANY;
                subFinal = null;
                matchingRuleID = null;
                dnAttributes = false;
                try {
                    avaSequence = ASN1Sequence.decodeAsSequence(filterElement);
                } catch (ASN1Exception ae) {
                    Debug.debugException(ae);
                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_CANNOT_DECODE_AVA.get(StaticUtils.getExceptionMessage(ae)), ae);
                }
                ASN1Element[] avaElements = avaSequence.elements();
                if (avaElements.length != 2) {
                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_INVALID_AVA_ELEMENT_COUNT.get(avaElements.length));
                }
                attrName = ASN1OctetString.decodeAsOctetString(avaElements[0]).stringValue();
                assertionValue = ASN1OctetString.decodeAsOctetString(avaElements[1]);
                break;
            }
            case -92: {
                ASN1Element[] subElements;
                ASN1Sequence subSequence;
                ASN1Sequence subFilterSequence;
                filterComps = NO_FILTERS;
                notComp = null;
                assertionValue = null;
                matchingRuleID = null;
                dnAttributes = false;
                try {
                    subFilterSequence = ASN1Sequence.decodeAsSequence(filterElement);
                } catch (ASN1Exception ae) {
                    Debug.debugException(ae);
                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_CANNOT_DECODE_SUBSTRING.get(StaticUtils.getExceptionMessage(ae)), ae);
                }
                ASN1Element[] subFilterElements = subFilterSequence.elements();
                if (subFilterElements.length != 2) {
                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_INVALID_SUBSTR_ASSERTION_COUNT.get(subFilterElements.length));
                }
                attrName = ASN1OctetString.decodeAsOctetString(subFilterElements[0]).stringValue();
                try {
                    subSequence = ASN1Sequence.decodeAsSequence(subFilterElements[1]);
                } catch (ASN1Exception ae) {
                    Debug.debugException(ae);
                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_CANNOT_DECODE_SUBSTRING.get(StaticUtils.getExceptionMessage(ae)), ae);
                }
                ASN1OctetString tempSubInitial = null;
                ASN1OctetString tempSubFinal = null;
                ArrayList<ASN1OctetString> subAnyList = new ArrayList<ASN1OctetString>(1);
                block34: for (ASN1Element subElement : subElements = subSequence.elements()) {
                    switch (subElement.getType()) {
                        case -128: {
                            if (tempSubInitial == null) {
                                tempSubInitial = ASN1OctetString.decodeAsOctetString(subElement);
                                continue block34;
                            }
                            throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_MULTIPLE_SUBINITIAL.get());
                        }
                        case -127: {
                            subAnyList.add(ASN1OctetString.decodeAsOctetString(subElement));
                            continue block34;
                        }
                        case -126: {
                            if (tempSubFinal == null) {
                                tempSubFinal = ASN1OctetString.decodeAsOctetString(subElement);
                                continue block34;
                            }
                            throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_MULTIPLE_SUBFINAL.get());
                        }
                        default: {
                            throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_INVALID_SUBSTR_TYPE.get(StaticUtils.toHex(subElement.getType())));
                        }
                    }
                }
                subInitial = tempSubInitial;
                subAny = subAnyList.toArray(new ASN1OctetString[subAnyList.size()]);
                subFinal = tempSubFinal;
                break;
            }
            case -121: {
                filterComps = NO_FILTERS;
                notComp = null;
                assertionValue = null;
                subInitial = null;
                subAny = NO_SUB_ANY;
                subFinal = null;
                matchingRuleID = null;
                dnAttributes = false;
                attrName = ASN1OctetString.decodeAsOctetString(filterElement).stringValue();
                break;
            }
            case -87: {
                ASN1Sequence emSequence;
                filterComps = NO_FILTERS;
                notComp = null;
                subInitial = null;
                subAny = NO_SUB_ANY;
                subFinal = null;
                try {
                    emSequence = ASN1Sequence.decodeAsSequence(filterElement);
                } catch (ASN1Exception ae) {
                    Debug.debugException(ae);
                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_CANNOT_DECODE_EXTMATCH.get(StaticUtils.getExceptionMessage(ae)), ae);
                }
                String tempAttrName = null;
                ASN1OctetString tempAssertionValue = null;
                String tempMatchingRuleID = null;
                boolean tempDNAttributes = false;
                block35: for (ASN1Element e : emSequence.elements()) {
                    switch (e.getType()) {
                        case -126: {
                            if (tempAttrName == null) {
                                tempAttrName = ASN1OctetString.decodeAsOctetString(e).stringValue();
                                continue block35;
                            }
                            throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_EXTMATCH_MULTIPLE_ATTRS.get());
                        }
                        case -127: {
                            if (tempMatchingRuleID == null) {
                                tempMatchingRuleID = ASN1OctetString.decodeAsOctetString(e).stringValue();
                                continue block35;
                            }
                            throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_EXTMATCH_MULTIPLE_MRIDS.get());
                        }
                        case -125: {
                            if (tempAssertionValue == null) {
                                tempAssertionValue = ASN1OctetString.decodeAsOctetString(e);
                                continue block35;
                            }
                            throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_EXTMATCH_MULTIPLE_VALUES.get());
                        }
                        case -124: {
                            try {
                                if (tempDNAttributes) {
                                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_EXTMATCH_MULTIPLE_DNATTRS.get());
                                }
                                tempDNAttributes = ASN1Boolean.decodeAsBoolean(e).booleanValue();
                                continue block35;
                            } catch (ASN1Exception ae) {
                                Debug.debugException(ae);
                                throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_EXTMATCH_DNATTRS_NOT_BOOLEAN.get(StaticUtils.getExceptionMessage(ae)), ae);
                            }
                        }
                        default: {
                            throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_EXTMATCH_INVALID_TYPE.get(StaticUtils.toHex(e.getType())));
                        }
                    }
                }
                if (tempAttrName == null && tempMatchingRuleID == null) {
                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_EXTMATCH_NO_ATTR_OR_MRID.get());
                }
                if (tempAssertionValue == null) {
                    throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_EXTMATCH_NO_VALUE.get());
                }
                attrName = tempAttrName;
                assertionValue = tempAssertionValue;
                matchingRuleID = tempMatchingRuleID;
                dnAttributes = tempDNAttributes;
                break;
            }
            default: {
                throw new LDAPException(ResultCode.DECODING_ERROR, LDAPMessages.ERR_FILTER_ELEMENT_INVALID_TYPE.get(StaticUtils.toHex(filterElement.getType())));
            }
        }
        return new Filter(null, filterType, filterComps, notComp, attrName, assertionValue, subInitial, subAny, subFinal, matchingRuleID, dnAttributes);
    }

    public byte getFilterType() {
        return this.filterType;
    }

    @NotNull
    public Filter[] getComponents() {
        return this.filterComps;
    }

    @Nullable
    public Filter getNOTComponent() {
        return this.notComp;
    }

    @Nullable
    public String getAttributeName() {
        return this.attrName;
    }

    @Nullable
    public String getAssertionValue() {
        if (this.assertionValue == null) {
            return null;
        }
        return this.assertionValue.stringValue();
    }

    @Nullable
    public byte[] getAssertionValueBytes() {
        if (this.assertionValue == null) {
            return null;
        }
        return this.assertionValue.getValue();
    }

    @Nullable
    public ASN1OctetString getRawAssertionValue() {
        return this.assertionValue;
    }

    @Nullable
    public String getSubInitialString() {
        if (this.subInitial == null) {
            return null;
        }
        return this.subInitial.stringValue();
    }

    @Nullable
    public byte[] getSubInitialBytes() {
        if (this.subInitial == null) {
            return null;
        }
        return this.subInitial.getValue();
    }

    @Nullable
    public ASN1OctetString getRawSubInitialValue() {
        return this.subInitial;
    }

    @NotNull
    public String[] getSubAnyStrings() {
        String[] subAnyStrings = new String[this.subAny.length];
        for (int i = 0; i < this.subAny.length; ++i) {
            subAnyStrings[i] = this.subAny[i].stringValue();
        }
        return subAnyStrings;
    }

    @NotNull
    public byte[][] getSubAnyBytes() {
        byte[][] subAnyBytes = new byte[this.subAny.length][];
        for (int i = 0; i < this.subAny.length; ++i) {
            subAnyBytes[i] = this.subAny[i].getValue();
        }
        return subAnyBytes;
    }

    @NotNull
    public ASN1OctetString[] getRawSubAnyValues() {
        return this.subAny;
    }

    @Nullable
    public String getSubFinalString() {
        if (this.subFinal == null) {
            return null;
        }
        return this.subFinal.stringValue();
    }

    @Nullable
    public byte[] getSubFinalBytes() {
        if (this.subFinal == null) {
            return null;
        }
        return this.subFinal.getValue();
    }

    @Nullable
    public ASN1OctetString getRawSubFinalValue() {
        return this.subFinal;
    }

    @Nullable
    public String getMatchingRuleID() {
        return this.matchingRuleID;
    }

    public boolean getDNAttributes() {
        return this.dnAttributes;
    }

    public boolean matchesEntry(@NotNull Entry entry) throws LDAPException {
        return this.matchesEntry(entry, entry.getSchema());
    }

    public boolean matchesEntry(@NotNull Entry entry, @Nullable Schema schema) throws LDAPException {
        Validator.ensureNotNull(entry);
        switch (this.filterType) {
            case -96: {
                for (Filter f : this.filterComps) {
                    if (f.matchesEntry(entry, schema)) continue;
                    return false;
                }
                return true;
            }
            case -95: {
                for (Filter f : this.filterComps) {
                    if (!f.matchesEntry(entry, schema)) continue;
                    return true;
                }
                return false;
            }
            case -94: {
                return !this.notComp.matchesEntry(entry, schema);
            }
            case -93: {
                Attribute a = entry.getAttribute(this.attrName, schema);
                if (a == null) {
                    return false;
                }
                MatchingRule matchingRule = MatchingRule.selectEqualityMatchingRule(this.attrName, schema);
                return matchingRule.matchesAnyValue(this.assertionValue, a.getRawValues());
            }
            case -92: {
                Attribute a = entry.getAttribute(this.attrName, schema);
                if (a == null) {
                    return false;
                }
                MatchingRule matchingRule = MatchingRule.selectSubstringMatchingRule(this.attrName, schema);
                for (ASN1OctetString v : a.getRawValues()) {
                    if (!matchingRule.matchesSubstring(v, this.subInitial, this.subAny, this.subFinal)) continue;
                    return true;
                }
                return false;
            }
            case -91: {
                Attribute a = entry.getAttribute(this.attrName, schema);
                if (a == null) {
                    return false;
                }
                MatchingRule matchingRule = MatchingRule.selectOrderingMatchingRule(this.attrName, schema);
                for (ASN1OctetString v : a.getRawValues()) {
                    if (matchingRule.compareValues(v, this.assertionValue) < 0) continue;
                    return true;
                }
                return false;
            }
            case -90: {
                Attribute a = entry.getAttribute(this.attrName, schema);
                if (a == null) {
                    return false;
                }
                MatchingRule matchingRule = MatchingRule.selectOrderingMatchingRule(this.attrName, schema);
                for (ASN1OctetString v : a.getRawValues()) {
                    if (matchingRule.compareValues(v, this.assertionValue) > 0) continue;
                    return true;
                }
                return false;
            }
            case -121: {
                return entry.hasAttribute(this.attrName);
            }
            case -88: {
                throw new LDAPException(ResultCode.NOT_SUPPORTED, LDAPMessages.ERR_FILTER_APPROXIMATE_MATCHING_NOT_SUPPORTED.get());
            }
            case -87: {
                return this.extensibleMatchFilterMatchesEntry(entry, schema);
            }
        }
        throw new LDAPException(ResultCode.PARAM_ERROR, LDAPMessages.ERR_FILTER_INVALID_TYPE.get());
    }

    private boolean extensibleMatchFilterMatchesEntry(@NotNull Entry entry, @Nullable Schema schema) throws LDAPException {
        if (this.attrName != null && this.matchingRuleID != null && !this.dnAttributes && (this.matchingRuleID.equalsIgnoreCase("jsonObjectFilterExtensibleMatch") || this.matchingRuleID.equals("1.3.6.1.4.1.30221.2.4.13"))) {
            JSONObjectFilter jsonObjectFilter;
            try {
                JSONObject jsonObject = new JSONObject(this.assertionValue.stringValue());
                jsonObjectFilter = JSONObjectFilter.decode(jsonObject);
            } catch (Exception e) {
                Debug.debugException(e);
                throw new LDAPException(ResultCode.INAPPROPRIATE_MATCHING, LDAPMessages.ERR_FILTER_EXTENSIBLE_MATCH_MALFORMED_JSON_OBJECT_FILTER.get(this.toString(), entry.getDN(), StaticUtils.getExceptionMessage(e)), e);
            }
            Attribute attr = entry.getAttribute(this.attrName, schema);
            if (attr != null) {
                for (ASN1OctetString v : attr.getRawValues()) {
                    try {
                        JSONObject jsonObject = new JSONObject(v.stringValue());
                        if (jsonObjectFilter.matchesJSONObject(jsonObject)) {
                            return true;
                        }
                    } catch (Exception e) {
                        Debug.debugException(e);
                    }
                }
            }
            return false;
        }
        throw new LDAPException(ResultCode.NOT_SUPPORTED, LDAPMessages.ERR_FILTER_EXTENSIBLE_MATCHING_NOT_SUPPORTED.get());
    }

    @NotNull
    public static Filter simplifyFilter(@NotNull Filter filter, boolean reOrderElements) {
        byte filterType = filter.filterType;
        switch (filterType) {
            case -96: 
            case -95: {
                break;
            }
            case -94: {
                return Filter.createNOTFilter(Filter.simplifyFilter(filter.notComp, reOrderElements));
            }
            default: {
                return filter;
            }
        }
        Filter[] components = filter.filterComps;
        if (components == null || components.length == 0) {
            return filter;
        }
        if (components.length == 1) {
            return Filter.simplifyFilter(components[0], reOrderElements);
        }
        LinkedHashSet<Filter> componentSet = new LinkedHashSet<Filter>(StaticUtils.computeMapCapacity(10));
        for (Filter f : components) {
            Filter simplifiedFilter = Filter.simplifyFilter(f, reOrderElements);
            if (simplifiedFilter.filterType == -96) {
                if (filterType == -96) {
                    componentSet.addAll(Arrays.asList(simplifiedFilter.filterComps));
                    continue;
                }
                componentSet.add(simplifiedFilter);
                continue;
            }
            if (simplifiedFilter.filterType == -95) {
                if (filterType == -95) {
                    componentSet.addAll(Arrays.asList(simplifiedFilter.filterComps));
                    continue;
                }
                componentSet.add(simplifiedFilter);
                continue;
            }
            componentSet.add(simplifiedFilter);
        }
        if (componentSet.size() == 1) {
            return (Filter)componentSet.iterator().next();
        }
        if (filterType == -96) {
            for (Filter f : componentSet) {
                if (f.filterType != -95 || f.filterComps.length != 0) continue;
                return f;
            }
        } else if (filterType == -95) {
            for (Filter f : componentSet) {
                if (f.filterType != -96 || f.filterComps.length != 0) continue;
                return f;
            }
        }
        if (reOrderElements) {
            TreeMap<Integer, LinkedHashSet<Filter>> m = new TreeMap<Integer, LinkedHashSet<Filter>>();
            for (Filter f : componentSet) {
                Integer slot;
                Filter prioritizeComp = f.filterType == -96 || f.filterType == -95 ? (f.filterComps.length > 0 ? f.filterComps[0] : f) : f;
                switch (prioritizeComp.filterType) {
                    case -93: {
                        if (prioritizeComp.attrName.equalsIgnoreCase("objectClass")) {
                            slot = 2;
                            break;
                        }
                        slot = 1;
                        break;
                    }
                    case -88: {
                        slot = 3;
                        break;
                    }
                    case -121: {
                        if (prioritizeComp.attrName.equalsIgnoreCase("objectClass")) {
                            slot = 9;
                            break;
                        }
                        slot = 4;
                        break;
                    }
                    case -92: {
                        if (prioritizeComp.subInitial == null) {
                            slot = 6;
                            break;
                        }
                        slot = 5;
                        break;
                    }
                    case -91: 
                    case -90: {
                        slot = 7;
                        break;
                    }
                    case -87: {
                        slot = 8;
                        break;
                    }
                    default: {
                        slot = 10;
                    }
                }
                LinkedHashSet<Filter> filterSet = (LinkedHashSet<Filter>)m.get(slot - 1);
                if (filterSet == null) {
                    filterSet = new LinkedHashSet<Filter>(StaticUtils.computeMapCapacity(10));
                    m.put(slot - 1, filterSet);
                }
                filterSet.add(f);
            }
            componentSet.clear();
            for (LinkedHashSet filterSet : m.values()) {
                componentSet.addAll(filterSet);
            }
        }
        if (filterType == -96) {
            return Filter.createANDFilter(componentSet);
        }
        return Filter.createORFilter(componentSet);
    }

    public int hashCode() {
        CaseIgnoreStringMatchingRule matchingRule = CaseIgnoreStringMatchingRule.getInstance();
        int hashCode = this.filterType;
        switch (this.filterType) {
            case -96: 
            case -95: {
                for (Filter f : this.filterComps) {
                    hashCode += f.hashCode();
                }
                break;
            }
            case -94: {
                hashCode += this.notComp.hashCode();
                break;
            }
            case -93: 
            case -91: 
            case -90: 
            case -88: {
                hashCode += StaticUtils.toLowerCase(this.attrName).hashCode();
                hashCode += matchingRule.normalize(this.assertionValue).hashCode();
                break;
            }
            case -92: {
                hashCode += StaticUtils.toLowerCase(this.attrName).hashCode();
                if (this.subInitial != null) {
                    hashCode += matchingRule.normalizeSubstring(this.subInitial, (byte)-128).hashCode();
                }
                for (ASN1OctetString s : this.subAny) {
                    hashCode += matchingRule.normalizeSubstring(s, (byte)-127).hashCode();
                }
                if (this.subFinal == null) break;
                hashCode += matchingRule.normalizeSubstring(this.subFinal, (byte)-126).hashCode();
                break;
            }
            case -121: {
                hashCode += StaticUtils.toLowerCase(this.attrName).hashCode();
                break;
            }
            case -87: {
                if (this.attrName != null) {
                    hashCode += StaticUtils.toLowerCase(this.attrName).hashCode();
                }
                if (this.matchingRuleID != null) {
                    hashCode += StaticUtils.toLowerCase(this.matchingRuleID).hashCode();
                }
                if (this.dnAttributes) {
                    ++hashCode;
                }
                hashCode += matchingRule.normalize(this.assertionValue).hashCode();
            }
        }
        return hashCode;
    }

    public boolean equals(@Nullable Object o) {
        if (o == null) {
            return false;
        }
        if (o == this) {
            return true;
        }
        if (!(o instanceof Filter)) {
            return false;
        }
        Filter f = (Filter)o;
        if (this.filterType != f.filterType) {
            return false;
        }
        CaseIgnoreStringMatchingRule matchingRule = CaseIgnoreStringMatchingRule.getInstance();
        switch (this.filterType) {
            case -96: 
            case -95: {
                if (this.filterComps.length != f.filterComps.length) {
                    return false;
                }
                HashSet<Filter> compSet = new HashSet<Filter>(StaticUtils.computeMapCapacity(10));
                compSet.addAll(Arrays.asList(this.filterComps));
                for (Filter filterComp : f.filterComps) {
                    if (compSet.remove(filterComp)) continue;
                    return false;
                }
                return true;
            }
            case -94: {
                return this.notComp.equals(f.notComp);
            }
            case -93: 
            case -91: 
            case -90: 
            case -88: {
                return this.attrName.equalsIgnoreCase(f.attrName) && matchingRule.valuesMatch(this.assertionValue, f.assertionValue);
            }
            case -92: {
                if (!this.attrName.equalsIgnoreCase(f.attrName)) {
                    return false;
                }
                if (this.subAny.length != f.subAny.length) {
                    return false;
                }
                if (this.subInitial == null) {
                    if (f.subInitial != null) {
                        return false;
                    }
                } else {
                    ASN1OctetString si2;
                    if (f.subInitial == null) {
                        return false;
                    }
                    ASN1OctetString si1 = matchingRule.normalizeSubstring(this.subInitial, (byte)-128);
                    if (!si1.equals(si2 = matchingRule.normalizeSubstring(f.subInitial, (byte)-128))) {
                        return false;
                    }
                }
                for (int i = 0; i < this.subAny.length; ++i) {
                    ASN1OctetString sa2;
                    ASN1OctetString sa1 = matchingRule.normalizeSubstring(this.subAny[i], (byte)-127);
                    if (sa1.equals(sa2 = matchingRule.normalizeSubstring(f.subAny[i], (byte)-127))) continue;
                    return false;
                }
                if (this.subFinal == null) {
                    if (f.subFinal != null) {
                        return false;
                    }
                } else {
                    ASN1OctetString sf2;
                    if (f.subFinal == null) {
                        return false;
                    }
                    ASN1OctetString sf1 = matchingRule.normalizeSubstring(this.subFinal, (byte)-126);
                    if (!sf1.equals(sf2 = matchingRule.normalizeSubstring(f.subFinal, (byte)-126))) {
                        return false;
                    }
                }
                return true;
            }
            case -121: {
                return this.attrName.equalsIgnoreCase(f.attrName);
            }
            case -87: {
                if (this.attrName == null) {
                    if (f.attrName != null) {
                        return false;
                    }
                } else {
                    if (f.attrName == null) {
                        return false;
                    }
                    if (!this.attrName.equalsIgnoreCase(f.attrName)) {
                        return false;
                    }
                }
                if (this.matchingRuleID == null) {
                    if (f.matchingRuleID != null) {
                        return false;
                    }
                } else {
                    if (f.matchingRuleID == null) {
                        return false;
                    }
                    if (!this.matchingRuleID.equalsIgnoreCase(f.matchingRuleID)) {
                        return false;
                    }
                }
                if (this.dnAttributes != f.dnAttributes) {
                    return false;
                }
                return matchingRule.valuesMatch(this.assertionValue, f.assertionValue);
            }
        }
        return false;
    }

    @NotNull
    public String toString() {
        if (this.filterString == null) {
            StringBuilder buffer = new StringBuilder();
            this.toString(buffer);
            this.filterString = buffer.toString();
        }
        return this.filterString;
    }

    public void toString(@NotNull StringBuilder buffer) {
        switch (this.filterType) {
            case -96: {
                buffer.append("(&");
                for (Filter f : this.filterComps) {
                    f.toString(buffer);
                }
                buffer.append(')');
                break;
            }
            case -95: {
                buffer.append("(|");
                for (Filter f : this.filterComps) {
                    f.toString(buffer);
                }
                buffer.append(')');
                break;
            }
            case -94: {
                buffer.append("(!");
                this.notComp.toString(buffer);
                buffer.append(')');
                break;
            }
            case -93: {
                buffer.append('(');
                buffer.append(this.attrName);
                buffer.append('=');
                Filter.encodeValue(this.assertionValue, buffer);
                buffer.append(')');
                break;
            }
            case -92: {
                buffer.append('(');
                buffer.append(this.attrName);
                buffer.append('=');
                if (this.subInitial != null) {
                    Filter.encodeValue(this.subInitial, buffer);
                }
                buffer.append('*');
                for (ASN1OctetString s : this.subAny) {
                    Filter.encodeValue(s, buffer);
                    buffer.append('*');
                }
                if (this.subFinal != null) {
                    Filter.encodeValue(this.subFinal, buffer);
                }
                buffer.append(')');
                break;
            }
            case -91: {
                buffer.append('(');
                buffer.append(this.attrName);
                buffer.append(">=");
                Filter.encodeValue(this.assertionValue, buffer);
                buffer.append(')');
                break;
            }
            case -90: {
                buffer.append('(');
                buffer.append(this.attrName);
                buffer.append("<=");
                Filter.encodeValue(this.assertionValue, buffer);
                buffer.append(')');
                break;
            }
            case -121: {
                buffer.append('(');
                buffer.append(this.attrName);
                buffer.append("=*)");
                break;
            }
            case -88: {
                buffer.append('(');
                buffer.append(this.attrName);
                buffer.append("~=");
                Filter.encodeValue(this.assertionValue, buffer);
                buffer.append(')');
                break;
            }
            case -87: {
                buffer.append('(');
                if (this.attrName != null) {
                    buffer.append(this.attrName);
                }
                if (this.dnAttributes) {
                    buffer.append(":dn");
                }
                if (this.matchingRuleID != null) {
                    buffer.append(':');
                    buffer.append(this.matchingRuleID);
                }
                buffer.append(":=");
                Filter.encodeValue(this.assertionValue, buffer);
                buffer.append(')');
            }
        }
    }

    @NotNull
    public String toNormalizedString() {
        if (this.normalizedString == null) {
            StringBuilder buffer = new StringBuilder();
            this.toNormalizedString(buffer);
            this.normalizedString = buffer.toString();
        }
        return this.normalizedString;
    }

    public void toNormalizedString(@NotNull StringBuilder buffer) {
        CaseIgnoreStringMatchingRule mr = CaseIgnoreStringMatchingRule.getInstance();
        switch (this.filterType) {
            case -96: {
                buffer.append("(&");
                for (Filter f : this.filterComps) {
                    f.toNormalizedString(buffer);
                }
                buffer.append(')');
                break;
            }
            case -95: {
                buffer.append("(|");
                for (Filter f : this.filterComps) {
                    f.toNormalizedString(buffer);
                }
                buffer.append(')');
                break;
            }
            case -94: {
                buffer.append("(!");
                this.notComp.toNormalizedString(buffer);
                buffer.append(')');
                break;
            }
            case -93: {
                buffer.append('(');
                buffer.append(StaticUtils.toLowerCase(this.attrName));
                buffer.append('=');
                Filter.encodeValue(mr.normalize(this.assertionValue), buffer);
                buffer.append(')');
                break;
            }
            case -92: {
                buffer.append('(');
                buffer.append(StaticUtils.toLowerCase(this.attrName));
                buffer.append('=');
                if (this.subInitial != null) {
                    Filter.encodeValue(mr.normalizeSubstring(this.subInitial, (byte)-128), buffer);
                }
                buffer.append('*');
                for (ASN1OctetString s : this.subAny) {
                    Filter.encodeValue(mr.normalizeSubstring(s, (byte)-127), buffer);
                    buffer.append('*');
                }
                if (this.subFinal != null) {
                    Filter.encodeValue(mr.normalizeSubstring(this.subFinal, (byte)-126), buffer);
                }
                buffer.append(')');
                break;
            }
            case -91: {
                buffer.append('(');
                buffer.append(StaticUtils.toLowerCase(this.attrName));
                buffer.append(">=");
                Filter.encodeValue(mr.normalize(this.assertionValue), buffer);
                buffer.append(')');
                break;
            }
            case -90: {
                buffer.append('(');
                buffer.append(StaticUtils.toLowerCase(this.attrName));
                buffer.append("<=");
                Filter.encodeValue(mr.normalize(this.assertionValue), buffer);
                buffer.append(')');
                break;
            }
            case -121: {
                buffer.append('(');
                buffer.append(StaticUtils.toLowerCase(this.attrName));
                buffer.append("=*)");
                break;
            }
            case -88: {
                buffer.append('(');
                buffer.append(StaticUtils.toLowerCase(this.attrName));
                buffer.append("~=");
                Filter.encodeValue(mr.normalize(this.assertionValue), buffer);
                buffer.append(')');
                break;
            }
            case -87: {
                buffer.append('(');
                if (this.attrName != null) {
                    buffer.append(StaticUtils.toLowerCase(this.attrName));
                }
                if (this.dnAttributes) {
                    buffer.append(":dn");
                }
                if (this.matchingRuleID != null) {
                    buffer.append(':');
                    buffer.append(StaticUtils.toLowerCase(this.matchingRuleID));
                }
                buffer.append(":=");
                Filter.encodeValue(mr.normalize(this.assertionValue), buffer);
                buffer.append(')');
            }
        }
    }

    @NotNull
    public static String encodeValue(@NotNull String value) {
        Validator.ensureNotNull(value);
        StringBuilder buffer = new StringBuilder();
        Filter.encodeValue(new ASN1OctetString(value), buffer);
        return buffer.toString();
    }

    @NotNull
    public static String encodeValue(@NotNull byte[] value) {
        Validator.ensureNotNull(value);
        StringBuilder buffer = new StringBuilder();
        Filter.encodeValue(new ASN1OctetString(value), buffer);
        return buffer.toString();
    }

    public static void encodeValue(@NotNull ASN1OctetString value, @NotNull StringBuilder buffer) {
        byte[] valueBytes = value.getValue();
        block6: for (int i = 0; i < valueBytes.length; ++i) {
            switch (StaticUtils.numBytesInUTF8CharacterWithFirstByte(valueBytes[i])) {
                case 1: {
                    if (valueBytes[i] <= 31 || valueBytes[i] == 40 || valueBytes[i] == 41 || valueBytes[i] == 42 || valueBytes[i] == 92 || valueBytes[i] == 127) {
                        buffer.append('\\');
                        StaticUtils.toHex(valueBytes[i], buffer);
                        continue block6;
                    }
                    buffer.append((char)valueBytes[i]);
                    continue block6;
                }
                case 2: {
                    buffer.append('\\');
                    StaticUtils.toHex(valueBytes[i++], buffer);
                    if (i >= valueBytes.length) continue block6;
                    buffer.append('\\');
                    StaticUtils.toHex(valueBytes[i], buffer);
                    continue block6;
                }
                case 3: {
                    buffer.append('\\');
                    StaticUtils.toHex(valueBytes[i++], buffer);
                    if (i < valueBytes.length) {
                        buffer.append('\\');
                        StaticUtils.toHex(valueBytes[i++], buffer);
                    }
                    if (i >= valueBytes.length) continue block6;
                    buffer.append('\\');
                    StaticUtils.toHex(valueBytes[i], buffer);
                    continue block6;
                }
                case 4: {
                    buffer.append('\\');
                    StaticUtils.toHex(valueBytes[i++], buffer);
                    if (i < valueBytes.length) {
                        buffer.append('\\');
                        StaticUtils.toHex(valueBytes[i++], buffer);
                    }
                    if (i < valueBytes.length) {
                        buffer.append('\\');
                        StaticUtils.toHex(valueBytes[i++], buffer);
                    }
                    if (i >= valueBytes.length) continue block6;
                    buffer.append('\\');
                    StaticUtils.toHex(valueBytes[i], buffer);
                    continue block6;
                }
                default: {
                    while (i < valueBytes.length) {
                        buffer.append('\\');
                        StaticUtils.toHex(valueBytes[i++], buffer);
                    }
                    break block0;
                }
            }
        }
    }

    public void toCode(@NotNull List<String> lineList, int indentSpaces, @Nullable String firstLinePrefix, @Nullable String lastLineSuffix) {
        StringBuilder buffer = new StringBuilder();
        for (int i = 0; i < indentSpaces; ++i) {
            buffer.append(' ');
        }
        String indent = buffer.toString();
        buffer.setLength(0);
        buffer.append(indent);
        if (firstLinePrefix != null) {
            buffer.append(firstLinePrefix);
        }
        switch (this.filterType) {
            case -96: 
            case -95: {
                if (this.filterType == -96) {
                    buffer.append("Filter.createANDFilter(");
                } else {
                    buffer.append("Filter.createORFilter(");
                }
                if (this.filterComps.length == 0) {
                    buffer.append(')');
                    if (lastLineSuffix != null) {
                        buffer.append(lastLineSuffix);
                    }
                    lineList.add(buffer.toString());
                    return;
                }
                for (int i = 0; i < this.filterComps.length; ++i) {
                    String suffix;
                    if (i == this.filterComps.length - 1) {
                        suffix = ")";
                        if (lastLineSuffix != null) {
                            suffix = suffix + lastLineSuffix;
                        }
                    } else {
                        suffix = ",";
                    }
                    this.filterComps[i].toCode(lineList, indentSpaces + 5, null, suffix);
                }
                return;
            }
            case -94: {
                buffer.append("Filter.createNOTFilter(");
                lineList.add(buffer.toString());
                String suffix = lastLineSuffix == null ? ")" : ')' + lastLineSuffix;
                this.notComp.toCode(lineList, indentSpaces + 5, null, suffix);
                return;
            }
            case -121: {
                buffer.append("Filter.createPresenceFilter(");
                lineList.add(buffer.toString());
                buffer.setLength(0);
                buffer.append(indent);
                buffer.append("     \"");
                buffer.append(this.attrName);
                buffer.append("\")");
                if (lastLineSuffix != null) {
                    buffer.append(lastLineSuffix);
                }
                lineList.add(buffer.toString());
                return;
            }
            case -93: 
            case -91: 
            case -90: 
            case -88: {
                if (this.filterType == -93) {
                    buffer.append("Filter.createEqualityFilter(");
                } else if (this.filterType == -91) {
                    buffer.append("Filter.createGreaterOrEqualFilter(");
                } else if (this.filterType == -90) {
                    buffer.append("Filter.createLessOrEqualFilter(");
                } else {
                    buffer.append("Filter.createApproximateMatchFilter(");
                }
                lineList.add(buffer.toString());
                buffer.setLength(0);
                buffer.append(indent);
                buffer.append("     \"");
                buffer.append(this.attrName);
                buffer.append("\",");
                lineList.add(buffer.toString());
                buffer.setLength(0);
                buffer.append(indent);
                buffer.append("     ");
                if (StaticUtils.isSensitiveToCodeAttribute(this.attrName)) {
                    buffer.append("\"---redacted-value---\"");
                } else if (StaticUtils.isPrintableString(this.assertionValue.getValue())) {
                    buffer.append('\"');
                    buffer.append(this.assertionValue.stringValue());
                    buffer.append('\"');
                } else {
                    StaticUtils.byteArrayToCode(this.assertionValue.getValue(), buffer);
                }
                buffer.append(')');
                if (lastLineSuffix != null) {
                    buffer.append(lastLineSuffix);
                }
                lineList.add(buffer.toString());
                return;
            }
            case -92: {
                buffer.append("Filter.createSubstringFilter(");
                lineList.add(buffer.toString());
                buffer.setLength(0);
                buffer.append(indent);
                buffer.append("     \"");
                buffer.append(this.attrName);
                buffer.append("\",");
                lineList.add(buffer.toString());
                boolean isRedacted = StaticUtils.isSensitiveToCodeAttribute(this.attrName);
                boolean isPrintable = true;
                if (this.subInitial != null) {
                    isPrintable = StaticUtils.isPrintableString(this.subInitial.getValue());
                }
                if (isPrintable && this.subAny != null) {
                    for (ASN1OctetString s : this.subAny) {
                        if (StaticUtils.isPrintableString(s.getValue())) continue;
                        isPrintable = false;
                        break;
                    }
                }
                if (isPrintable && this.subFinal != null) {
                    isPrintable = StaticUtils.isPrintableString(this.subFinal.getValue());
                }
                buffer.setLength(0);
                buffer.append(indent);
                buffer.append("     ");
                if (this.subInitial == null) {
                    buffer.append("null");
                } else if (isRedacted) {
                    buffer.append("\"---redacted-subInitial---\"");
                } else if (isPrintable) {
                    buffer.append('\"');
                    buffer.append(this.subInitial.stringValue());
                    buffer.append('\"');
                } else {
                    StaticUtils.byteArrayToCode(this.subInitial.getValue(), buffer);
                }
                buffer.append(',');
                lineList.add(buffer.toString());
                buffer.setLength(0);
                buffer.append(indent);
                buffer.append("     ");
                if (this.subAny == null || this.subAny.length == 0) {
                    buffer.append("null,");
                    lineList.add(buffer.toString());
                } else if (isRedacted) {
                    buffer.append("new String[]");
                    lineList.add(buffer.toString());
                    lineList.add(indent + "     {");
                    for (int i = 0; i < this.subAny.length; ++i) {
                        buffer.setLength(0);
                        buffer.append(indent);
                        buffer.append("       \"---redacted-subAny-");
                        buffer.append(i + 1);
                        buffer.append("---\"");
                        if (i < this.subAny.length - 1) {
                            buffer.append(',');
                        }
                        lineList.add(buffer.toString());
                    }
                    lineList.add(indent + "     },");
                } else if (isPrintable) {
                    buffer.append("new String[]");
                    lineList.add(buffer.toString());
                    lineList.add(indent + "     {");
                    for (int i = 0; i < this.subAny.length; ++i) {
                        buffer.setLength(0);
                        buffer.append(indent);
                        buffer.append("       \"");
                        buffer.append(this.subAny[i].stringValue());
                        buffer.append('\"');
                        if (i < this.subAny.length - 1) {
                            buffer.append(',');
                        }
                        lineList.add(buffer.toString());
                    }
                    lineList.add(indent + "     },");
                } else {
                    buffer.append("new String[]");
                    lineList.add(buffer.toString());
                    lineList.add(indent + "     {");
                    for (int i = 0; i < this.subAny.length; ++i) {
                        buffer.setLength(0);
                        buffer.append(indent);
                        buffer.append("       ");
                        StaticUtils.byteArrayToCode(this.subAny[i].getValue(), buffer);
                        if (i < this.subAny.length - 1) {
                            buffer.append(',');
                        }
                        lineList.add(buffer.toString());
                    }
                    lineList.add(indent + "     },");
                }
                buffer.setLength(0);
                buffer.append(indent);
                buffer.append("     ");
                if (this.subFinal == null) {
                    buffer.append("null)");
                } else if (isRedacted) {
                    buffer.append("\"---redacted-subFinal---\")");
                } else if (isPrintable) {
                    buffer.append('\"');
                    buffer.append(this.subFinal.stringValue());
                    buffer.append("\")");
                } else {
                    StaticUtils.byteArrayToCode(this.subFinal.getValue(), buffer);
                    buffer.append(')');
                }
                if (lastLineSuffix != null) {
                    buffer.append(lastLineSuffix);
                }
                lineList.add(buffer.toString());
                return;
            }
            case -87: {
                buffer.append("Filter.createExtensibleMatchFilter(");
                lineList.add(buffer.toString());
                buffer.setLength(0);
                buffer.append(indent);
                buffer.append("     ");
                if (this.attrName == null) {
                    buffer.append("null, // Attribute Description");
                } else {
                    buffer.append('\"');
                    buffer.append(this.attrName);
                    buffer.append("\",");
                }
                lineList.add(buffer.toString());
                buffer.setLength(0);
                buffer.append(indent);
                buffer.append("     ");
                if (this.matchingRuleID == null) {
                    buffer.append("null, // Matching Rule ID");
                } else {
                    buffer.append('\"');
                    buffer.append(this.matchingRuleID);
                    buffer.append("\",");
                }
                lineList.add(buffer.toString());
                buffer.setLength(0);
                buffer.append(indent);
                buffer.append("     ");
                buffer.append(this.dnAttributes);
                buffer.append(", // DN Attributes");
                lineList.add(buffer.toString());
                buffer.setLength(0);
                buffer.append(indent);
                buffer.append("     ");
                if (this.attrName != null && StaticUtils.isSensitiveToCodeAttribute(this.attrName)) {
                    buffer.append("\"---redacted-value---\")");
                } else if (StaticUtils.isPrintableString(this.assertionValue.getValue())) {
                    buffer.append('\"');
                    buffer.append(this.assertionValue.stringValue());
                    buffer.append("\")");
                } else {
                    StaticUtils.byteArrayToCode(this.assertionValue.getValue(), buffer);
                    buffer.append(')');
                }
                if (lastLineSuffix != null) {
                    buffer.append(lastLineSuffix);
                }
                lineList.add(buffer.toString());
                return;
            }
        }
    }
}

