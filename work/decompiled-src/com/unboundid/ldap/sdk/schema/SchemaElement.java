/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.schema;

import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.schema.SchemaElementType;
import com.unboundid.ldap.sdk.schema.SchemaMessages;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_THREADSAFE)
public abstract class SchemaElement
implements Serializable {
    private static boolean allowEmptyDescription = Boolean.getBoolean("com.unboundid.ldap.sdk.schema.AllowEmptyDescription");
    private static final long serialVersionUID = -8249972237068748580L;

    public static boolean allowEmptyDescription() {
        return allowEmptyDescription;
    }

    public static void setAllowEmptyDescription(boolean allowEmptyDescription) {
        SchemaElement.allowEmptyDescription = allowEmptyDescription;
    }

    static int skipSpaces(@NotNull String s, int startPos, int length) throws LDAPException {
        int pos;
        for (pos = startPos; pos < length && s.charAt(pos) == ' '; ++pos) {
        }
        if (pos >= length) {
            throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_SKIP_SPACES_NO_CLOSE_PAREN.get(s));
        }
        return pos;
    }

    private static int readEscapedHexString(@NotNull String s, int startPos, int length, @NotNull String componentName, @NotNull StringBuilder buffer) throws LDAPException {
        int pos;
        ByteBuffer byteBuffer = ByteBuffer.allocate(length - pos);
        for (pos = startPos; pos < length; ++pos) {
            byte b;
            switch (s.charAt(pos++)) {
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
                    throw new LDAPException(ResultCode.INVALID_ATTRIBUTE_SYNTAX, SchemaMessages.ERR_SCHEMA_ELEM_INVALID_HEX_CHAR.get(s, Character.valueOf(s.charAt(pos - 1)), pos - 1, componentName));
                }
            }
            if (pos >= length) {
                throw new LDAPException(ResultCode.INVALID_ATTRIBUTE_SYNTAX, SchemaMessages.ERR_SCHEMA_ELEM_MISSING_HEX_CHAR.get(s, componentName));
            }
            switch (s.charAt(pos++)) {
                case '0': {
                    byteBuffer.put(b);
                    break;
                }
                case '1': {
                    byteBuffer.put((byte)(b | 1));
                    break;
                }
                case '2': {
                    byteBuffer.put((byte)(b | 2));
                    break;
                }
                case '3': {
                    byteBuffer.put((byte)(b | 3));
                    break;
                }
                case '4': {
                    byteBuffer.put((byte)(b | 4));
                    break;
                }
                case '5': {
                    byteBuffer.put((byte)(b | 5));
                    break;
                }
                case '6': {
                    byteBuffer.put((byte)(b | 6));
                    break;
                }
                case '7': {
                    byteBuffer.put((byte)(b | 7));
                    break;
                }
                case '8': {
                    byteBuffer.put((byte)(b | 8));
                    break;
                }
                case '9': {
                    byteBuffer.put((byte)(b | 9));
                    break;
                }
                case 'A': 
                case 'a': {
                    byteBuffer.put((byte)(b | 0xA));
                    break;
                }
                case 'B': 
                case 'b': {
                    byteBuffer.put((byte)(b | 0xB));
                    break;
                }
                case 'C': 
                case 'c': {
                    byteBuffer.put((byte)(b | 0xC));
                    break;
                }
                case 'D': 
                case 'd': {
                    byteBuffer.put((byte)(b | 0xD));
                    break;
                }
                case 'E': 
                case 'e': {
                    byteBuffer.put((byte)(b | 0xE));
                    break;
                }
                case 'F': 
                case 'f': {
                    byteBuffer.put((byte)(b | 0xF));
                    break;
                }
                default: {
                    throw new LDAPException(ResultCode.INVALID_ATTRIBUTE_SYNTAX, SchemaMessages.ERR_SCHEMA_ELEM_INVALID_HEX_CHAR.get(s, Character.valueOf(s.charAt(pos - 1)), pos - 1, componentName));
                }
            }
            if (pos + 1 >= length || s.charAt(pos) != '\\' || !StaticUtils.isHex(s.charAt(pos + 1))) break;
        }
        byteBuffer.flip();
        byte[] byteArray = new byte[byteBuffer.limit()];
        byteBuffer.get(byteArray);
        buffer.append(StaticUtils.toUTF8String(byteArray));
        return pos;
    }

    static int readQDString(@NotNull String s, int startPos, int length, @NotNull String componentName, @NotNull StringBuilder buffer) throws LDAPException {
        char c;
        if (s.charAt(startPos) != '\'') {
            throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_EXPECTED_SINGLE_QUOTE.get(s, startPos, componentName));
        }
        int pos = startPos + 1;
        while (pos < length && (c = s.charAt(pos++)) != '\'') {
            if (c == '\\') {
                if (pos >= length) {
                    throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_ENDS_WITH_BACKSLASH.get(s, componentName));
                }
                pos = SchemaElement.readEscapedHexString(s, pos, length, componentName, buffer);
                continue;
            }
            buffer.append(c);
        }
        if (pos >= length || s.charAt(pos) != ' ' && s.charAt(pos) != ')') {
            throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_NO_CLOSING_PAREN.get(s, componentName));
        }
        if (!(buffer.length() != 0 || allowEmptyDescription && componentName.equalsIgnoreCase("DESC"))) {
            throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_EMPTY_QUOTES.get(s, componentName));
        }
        return pos;
    }

    static int readQDStrings(@NotNull String s, int startPos, int length, @NotNull String componentName, @NotNull ArrayList<String> valueList) throws LDAPException {
        char c = s.charAt(startPos);
        if (c == '\'') {
            StringBuilder buffer = new StringBuilder();
            int returnPos = SchemaElement.readQDString(s, startPos, length, componentName, buffer);
            valueList.add(buffer.toString());
            return returnPos;
        }
        if (c == '(') {
            int pos;
            block6: {
                pos = startPos + 1;
                while (true) {
                    if ((c = s.charAt(pos = SchemaElement.skipSpaces(s, pos, length))) == ')') {
                        ++pos;
                        break block6;
                    }
                    if (c != '\'') break;
                    StringBuilder buffer = new StringBuilder();
                    pos = SchemaElement.readQDString(s, pos, length, componentName, buffer);
                    valueList.add(buffer.toString());
                }
                throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_EXPECTED_QUOTE_OR_PAREN.get(s, startPos, componentName));
            }
            if (valueList.isEmpty()) {
                throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_EMPTY_STRING_LIST.get(s, componentName));
            }
            if (pos >= length || s.charAt(pos) != ' ' && s.charAt(pos) != ')') {
                throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_NO_SPACE_AFTER_QUOTE.get(s, componentName));
            }
            return pos;
        }
        throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_EXPECTED_QUOTE_OR_PAREN.get(s, startPos, componentName));
    }

    static int readOID(@NotNull String s, int startPos, int length, @NotNull StringBuilder buffer) throws LDAPException {
        boolean lastWasQuote = false;
        for (int pos = startPos; pos < length; ++pos) {
            char c = s.charAt(pos);
            if (c == ' ' || c == '$' || c == ')') {
                if (buffer.length() == 0) {
                    throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_EMPTY_OID.get(s));
                }
                return pos;
            }
            if (c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '-' || c == '.' || c == '_' || c == '{' || c == '}') {
                if (lastWasQuote) {
                    throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_UNEXPECTED_CHAR_IN_OID.get(s, pos - 1));
                }
                buffer.append(c);
                continue;
            }
            if (c == '\'') {
                if (buffer.length() == 0) continue;
                lastWasQuote = true;
                continue;
            }
            throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_UNEXPECTED_CHAR_IN_OID.get(s, pos));
        }
        throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_NO_SPACE_AFTER_OID.get(s));
    }

    static int readOIDs(@NotNull String s, int startPos, int length, @NotNull String componentName, @NotNull ArrayList<String> valueList) throws LDAPException {
        char c = s.charAt(startPos);
        if (c == '(') {
            int pos;
            block6: {
                pos = startPos + 1;
                while (true) {
                    StringBuilder buffer;
                    if ((c = s.charAt(pos = SchemaElement.skipSpaces(s, pos, length))) == ')') {
                        ++pos;
                        break block6;
                    }
                    if (c == '$') {
                        ++pos;
                        pos = SchemaElement.skipSpaces(s, pos, length);
                        buffer = new StringBuilder();
                        pos = SchemaElement.readOID(s, pos, length, buffer);
                        valueList.add(buffer.toString());
                        continue;
                    }
                    if (!valueList.isEmpty()) break;
                    buffer = new StringBuilder();
                    pos = SchemaElement.readOID(s, pos, length, buffer);
                    valueList.add(buffer.toString());
                }
                throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_UNEXPECTED_CHAR_IN_OID_LIST.get(s, pos, componentName));
            }
            if (valueList.isEmpty()) {
                throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_EMPTY_OID_LIST.get(s, componentName));
            }
            if (pos >= length) {
                throw new LDAPException(ResultCode.DECODING_ERROR, SchemaMessages.ERR_SCHEMA_ELEM_NO_SPACE_AFTER_OID_LIST.get(s, componentName));
            }
            return pos;
        }
        StringBuilder buffer = new StringBuilder();
        int returnPos = SchemaElement.readOID(s, startPos, length, buffer);
        valueList.add(buffer.toString());
        return returnPos;
    }

    static void encodeValue(@NotNull String value, @NotNull StringBuilder buffer) {
        int length = value.length();
        for (int i = 0; i < length; ++i) {
            char c = value.charAt(i);
            if (c < ' ' || c > '~' || c == '\\' || c == '\'') {
                StaticUtils.hexEncode(c, buffer);
                continue;
            }
            buffer.append(c);
        }
    }

    @NotNull
    public abstract SchemaElementType getSchemaElementType();

    public abstract int hashCode();

    public abstract boolean equals(@Nullable Object var1);

    protected static boolean extensionsEqual(@NotNull Map<String, String[]> m1, @NotNull Map<String, String[]> m2) {
        if (m1.isEmpty()) {
            return m2.isEmpty();
        }
        if (m1.size() != m2.size()) {
            return false;
        }
        for (Map.Entry<String, String[]> e : m1.entrySet()) {
            String[] v2;
            String[] v1 = e.getValue();
            if (StaticUtils.arraysEqualOrderIndependent(v1, v2 = m2.get(e.getKey()))) continue;
            return false;
        }
        return true;
    }

    @Nullable
    static String[] toArray(@Nullable Collection<String> c) {
        if (c == null) {
            return null;
        }
        return c.toArray(StaticUtils.NO_STRINGS);
    }

    @NotNull
    public abstract String toString();
}

