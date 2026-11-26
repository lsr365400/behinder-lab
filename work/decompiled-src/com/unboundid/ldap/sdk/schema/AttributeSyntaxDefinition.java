/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.schema;

import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.schema.SchemaElement;
import com.unboundid.ldap.sdk.schema.SchemaElementType;
import com.unboundid.ldap.sdk.schema.SchemaMessages;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class AttributeSyntaxDefinition
extends SchemaElement {
    private static final long serialVersionUID = 8593718232711987488L;
    @NotNull
    private final Map<String, String[]> extensions;
    @Nullable
    private final String description;
    @NotNull
    private final String attributeSyntaxString;
    @NotNull
    private final String oid;

    public AttributeSyntaxDefinition(@NotNull String s) throws LDAPException {
        LinkedHashMap<String, String[]> exts;
        String descr;
        block9: {
            String token;
            Validator.ensureNotNull(s);
            this.attributeSyntaxString = s.trim();
            int length = this.attributeSyntaxString.length();
            if (length == 0) {
                throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_ATTRSYNTAX_DECODE_EMPTY.get());
            }
            if (this.attributeSyntaxString.charAt(0) != '(') {
                throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_ATTRSYNTAX_DECODE_NO_OPENING_PAREN.get(this.attributeSyntaxString));
            }
            int pos = AttributeSyntaxDefinition.skipSpaces(this.attributeSyntaxString, 1, length);
            StringBuilder buffer = new StringBuilder();
            pos = AttributeSyntaxDefinition.readOID(this.attributeSyntaxString, pos, length, buffer);
            this.oid = buffer.toString();
            descr = null;
            exts = new LinkedHashMap<String, String[]>(StaticUtils.computeMapCapacity(5));
            while (true) {
                int tokenStartPos = pos = AttributeSyntaxDefinition.skipSpaces(this.attributeSyntaxString, pos, length);
                while (pos < length && this.attributeSyntaxString.charAt(pos) != ' ') {
                    ++pos;
                }
                token = this.attributeSyntaxString.substring(tokenStartPos, pos);
                String lowerToken = StaticUtils.toLowerCase(token);
                if (lowerToken.equals(")")) {
                    if (pos < length) {
                        throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_ATTRSYNTAX_DECODE_CLOSE_NOT_AT_END.get(this.attributeSyntaxString));
                    }
                    break block9;
                }
                if (lowerToken.equals("desc")) {
                    if (descr == null) {
                        pos = AttributeSyntaxDefinition.skipSpaces(this.attributeSyntaxString, pos, length);
                        buffer = new StringBuilder();
                        pos = AttributeSyntaxDefinition.readQDString(this.attributeSyntaxString, pos, length, token, buffer);
                        descr = buffer.toString();
                        continue;
                    }
                    throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_ATTRSYNTAX_DECODE_MULTIPLE_DESC.get(this.attributeSyntaxString));
                }
                if (!lowerToken.startsWith("x-")) break;
                pos = AttributeSyntaxDefinition.skipSpaces(this.attributeSyntaxString, pos, length);
                ArrayList<String> valueList = new ArrayList<String>(5);
                pos = AttributeSyntaxDefinition.readQDStrings(this.attributeSyntaxString, pos, length, token, valueList);
                String[] values2 = new String[valueList.size()];
                valueList.toArray(values2);
                if (exts.containsKey(token)) {
                    throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_ATTRSYNTAX_DECODE_DUP_EXT.get(this.attributeSyntaxString, token));
                }
                exts.put(token, values2);
            }
            throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_ATTRSYNTAX_DECODE_UNEXPECTED_TOKEN.get(this.attributeSyntaxString, token));
        }
        this.description = descr;
        this.extensions = Collections.unmodifiableMap(exts);
    }

    public AttributeSyntaxDefinition(@NotNull String oid, @Nullable String description, @Nullable Map<String, String[]> extensions) {
        Validator.ensureNotNull(oid);
        this.oid = oid;
        this.description = description;
        this.extensions = extensions == null ? Collections.emptyMap() : Collections.unmodifiableMap(extensions);
        StringBuilder buffer = new StringBuilder();
        this.createDefinitionString(buffer);
        this.attributeSyntaxString = buffer.toString();
    }

    private void createDefinitionString(@NotNull StringBuilder buffer) {
        buffer.append("( ");
        buffer.append(this.oid);
        if (this.description != null) {
            buffer.append(" DESC '");
            AttributeSyntaxDefinition.encodeValue(this.description, buffer);
            buffer.append('\'');
        }
        for (Map.Entry<String, String[]> e : this.extensions.entrySet()) {
            String name = e.getKey();
            String[] values2 = e.getValue();
            if (values2.length == 1) {
                buffer.append(' ');
                buffer.append(name);
                buffer.append(" '");
                AttributeSyntaxDefinition.encodeValue(values2[0], buffer);
                buffer.append('\'');
                continue;
            }
            buffer.append(' ');
            buffer.append(name);
            buffer.append(" (");
            for (String value : values2) {
                buffer.append(" '");
                AttributeSyntaxDefinition.encodeValue(value, buffer);
                buffer.append('\'');
            }
            buffer.append(" )");
        }
        buffer.append(" )");
    }

    @NotNull
    public String getOID() {
        return this.oid;
    }

    @Nullable
    public String getDescription() {
        return this.description;
    }

    @NotNull
    public Map<String, String[]> getExtensions() {
        return this.extensions;
    }

    @Override
    @NotNull
    public SchemaElementType getSchemaElementType() {
        return SchemaElementType.ATTRIBUTE_SYNTAX;
    }

    @Override
    public int hashCode() {
        return this.oid.hashCode();
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (o == null) {
            return false;
        }
        if (o == this) {
            return true;
        }
        if (!(o instanceof AttributeSyntaxDefinition)) {
            return false;
        }
        AttributeSyntaxDefinition d = (AttributeSyntaxDefinition)o;
        return this.oid.equals(d.oid) && StaticUtils.bothNullOrEqualIgnoreCase(this.description, d.description) && AttributeSyntaxDefinition.extensionsEqual(this.extensions, d.extensions);
    }

    @Override
    @NotNull
    public String toString() {
        return this.attributeSyntaxString;
    }
}

