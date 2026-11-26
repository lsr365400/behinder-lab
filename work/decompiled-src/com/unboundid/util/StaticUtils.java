/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPConnectionOptions;
import com.unboundid.ldap.sdk.NameResolver;
import com.unboundid.util.ByteStringBuffer;
import com.unboundid.util.Debug;
import com.unboundid.util.ExampleCommandLineArgument;
import com.unboundid.util.LDAPSDKException;
import com.unboundid.util.LDAPSDKRuntimeException;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ObjectPair;
import com.unboundid.util.ThreadLocalRandom;
import com.unboundid.util.ThreadLocalSecureRandom;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.UtilityMessages;
import com.unboundid.util.Validator;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.lang.reflect.Array;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.TimeZone;
import java.util.TreeSet;
import java.util.UUID;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class StaticUtils {
    @NotNull
    public static final byte[] NO_BYTES = new byte[0];
    @NotNull
    public static final char[] NO_CHARS = new char[0];
    @NotNull
    public static final Control[] NO_CONTROLS = new Control[0];
    @NotNull
    public static final int[] NO_INTS = new int[0];
    @NotNull
    public static final String[] NO_STRINGS = new String[0];
    @NotNull
    public static final String EOL = StaticUtils.getSystemProperty("line.separator", "\n");
    @NotNull
    public static final String EOL_CR_LF = "\r\n";
    @NotNull
    public static final String EOL_LF = "\n";
    @NotNull
    public static final byte[] EOL_BYTES = StaticUtils.getBytes(EOL);
    @NotNull
    public static final byte[] EOL_BYTES_CR_LF = StaticUtils.getBytes("\r\n");
    @NotNull
    public static final byte[] EOL_BYTES_LF = StaticUtils.getBytes("\n");
    private static final boolean IS_WITHIN_UNIT_TESTS = Boolean.getBoolean("com.unboundid.ldap.sdk.RunningUnitTests") || Boolean.getBoolean("com.unboundid.directory.server.RunningUnitTests");
    @NotNull
    private static final ThreadLocal<SimpleDateFormat> GENERALIZED_TIME_FORMATTERS = new ThreadLocal();
    @NotNull
    private static final ThreadLocal<SimpleDateFormat> RFC_3339_TIME_FORMATTERS = new ThreadLocal();
    @NotNull
    private static final TimeZone UTC_TIME_ZONE = TimeZone.getTimeZone("UTC");
    @NotNull
    private static volatile Set<String> TO_CODE_SENSITIVE_ATTRIBUTE_NAMES = StaticUtils.setOf("userpassword", "2.5.4.35", "authpassword", "1.3.6.1.4.1.4203.1.3.4");
    public static final int TERMINAL_WIDTH_COLUMNS;
    @NotNull
    private static final char[] LOWERCASE_LETTERS;
    @NotNull
    private static final char[] NUMERIC_DIGITS;
    @NotNull
    private static final char[] ALPHANUMERIC_CHARACTERS;

    private StaticUtils() {
    }

    @NotNull
    public static Properties getSystemProperties(@Nullable String ... propertyNames) {
        try {
            Properties properties = System.getProperties();
            String forceThrowPropertyName = StaticUtils.class.getName() + ".forceGetSystemPropertiesToThrow";
            String forceThrowPropertyValue = properties.getProperty(forceThrowPropertyName);
            if (forceThrowPropertyValue != null) {
                throw new SecurityException(forceThrowPropertyName + '=' + forceThrowPropertyValue);
            }
            return properties;
        } catch (SecurityException e) {
            Debug.debugException(e);
            Properties properties = new Properties();
            if (propertyNames != null) {
                for (String propertyName : propertyNames) {
                    String propertyValue = System.getProperty(propertyName);
                    if (propertyValue == null) continue;
                    properties.put(propertyName, propertyValue);
                }
            }
            return properties;
        }
    }

    @Nullable
    public static String getSystemProperty(@NotNull String name) {
        try {
            return System.getProperty(name);
        } catch (Throwable t2) {
            Debug.debugException(t2);
            return null;
        }
    }

    @Nullable
    public static String getSystemProperty(@NotNull String name, @Nullable String defaultValue) {
        try {
            return System.getProperty(name, defaultValue);
        } catch (Throwable t2) {
            Debug.debugException(t2);
            return defaultValue;
        }
    }

    @Nullable
    public static String setSystemProperty(@NotNull String name, @Nullable String value) {
        try {
            if (value == null) {
                return System.clearProperty(name);
            }
            return System.setProperty(name, value);
        } catch (Throwable t2) {
            Debug.debugException(t2);
            return null;
        }
    }

    @Nullable
    public static String clearSystemProperty(@NotNull String name) {
        try {
            return System.clearProperty(name);
        } catch (Throwable t2) {
            Debug.debugException(t2);
            return null;
        }
    }

    @NotNull
    public static Map<String, String> getEnvironmentVariables() {
        try {
            return System.getenv();
        } catch (Throwable t2) {
            Debug.debugException(t2);
            return Collections.emptyMap();
        }
    }

    @Nullable
    public static String getEnvironmentVariable(@NotNull String name) {
        try {
            return System.getenv(name);
        } catch (Throwable t2) {
            Debug.debugException(t2);
            return null;
        }
    }

    @Nullable
    public static String getEnvironmentVariable(@NotNull String name, @Nullable String defaultValue) {
        String value = StaticUtils.getEnvironmentVariable(name);
        if (value == null) {
            return defaultValue;
        }
        return value;
    }

    public static void setLoggerLevel(@NotNull Logger logger, @NotNull Level logLevel) {
        try {
            logger.setLevel(logLevel);
        } catch (Throwable t2) {
            Debug.debugException(t2);
        }
    }

    public static void setLogHandlerLevel(@NotNull Handler logHandler, @NotNull Level logLevel) {
        try {
            logHandler.setLevel(logLevel);
        } catch (Throwable t2) {
            Debug.debugException(t2);
        }
    }

    @NotNull
    public static byte[] getBytes(@Nullable String s) {
        int length;
        if (s == null || (length = s.length()) == 0) {
            return NO_BYTES;
        }
        byte[] b = new byte[length];
        for (int i = 0; i < length; ++i) {
            char c = s.charAt(i);
            if (c > '\u007f') {
                return s.getBytes(StandardCharsets.UTF_8);
            }
            b[i] = (byte)(c & 0x7F);
        }
        return b;
    }

    public static boolean isASCIIString(@NotNull byte[] b) {
        for (byte by : b) {
            if ((by & 0x80) != 128) continue;
            return false;
        }
        return true;
    }

    public static boolean isASCIIString(@NotNull String s) {
        return StaticUtils.isASCIIString(StaticUtils.getBytes(s));
    }

    public static boolean isPrintable(char c) {
        if (c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9') {
            return true;
        }
        switch (c) {
            case ' ': 
            case '\'': 
            case '(': 
            case ')': 
            case '+': 
            case ',': 
            case '-': 
            case '.': 
            case '/': 
            case ':': 
            case '=': 
            case '?': {
                return true;
            }
        }
        return false;
    }

    public static boolean isPrintableString(@NotNull byte[] b) {
        block3: for (byte by : b) {
            if ((by & 0x80) == 128) {
                return false;
            }
            if (by >= 97 && by <= 122 || by >= 65 && by <= 90 || by >= 48 && by <= 57) continue;
            switch (by) {
                case 32: 
                case 39: 
                case 40: 
                case 41: 
                case 43: 
                case 44: 
                case 45: 
                case 46: 
                case 47: 
                case 58: 
                case 61: 
                case 63: {
                    continue block3;
                }
                default: {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean isPrintableString(@NotNull String s) {
        int length = s.length();
        block3: for (int i = 0; i < length; ++i) {
            char c = s.charAt(i);
            if ((c & 0x80) == 128) {
                return false;
            }
            if (c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9') continue;
            switch (c) {
                case ' ': 
                case '\'': 
                case '(': 
                case ')': 
                case '+': 
                case ',': 
                case '-': 
                case '.': 
                case '/': 
                case ':': 
                case '=': 
                case '?': {
                    continue block3;
                }
                default: {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean isLikelyDisplayableCharacter(int codePoint) {
        int charType = Character.getType(codePoint);
        switch (charType) {
            case 1: 
            case 2: 
            case 3: 
            case 4: 
            case 5: 
            case 9: 
            case 10: 
            case 11: 
            case 12: 
            case 20: 
            case 21: 
            case 22: 
            case 23: 
            case 24: 
            case 25: 
            case 26: 
            case 28: 
            case 29: 
            case 30: {
                return true;
            }
        }
        return false;
    }

    public static boolean isLikelyDisplayableString(@NotNull String s) {
        int codePoint;
        for (int pos = 0; pos < s.length(); pos += Character.charCount(codePoint)) {
            codePoint = s.codePointAt(pos);
            if (StaticUtils.isLikelyDisplayableCharacter(codePoint)) continue;
            return false;
        }
        return true;
    }

    public static boolean isValidUTF8(@NotNull byte[] b) {
        int i = 0;
        while (i < b.length) {
            byte currentByte;
            if (((currentByte = b[i++]) & 0x80) == 0) continue;
            if ((currentByte & 0xE0) == 192) {
                if (!StaticUtils.hasExpectedSubsequentUTF8Bytes(b, i, 1)) {
                    return false;
                }
                ++i;
                continue;
            }
            if ((currentByte & 0xF0) == 224) {
                if (!StaticUtils.hasExpectedSubsequentUTF8Bytes(b, i, 2)) {
                    return false;
                }
                i += 2;
                continue;
            }
            if ((currentByte & 0xF8) == 240) {
                if (!StaticUtils.hasExpectedSubsequentUTF8Bytes(b, i, 3)) {
                    return false;
                }
                i += 3;
                continue;
            }
            if ((currentByte & 0xFC) == 248) {
                if (!StaticUtils.hasExpectedSubsequentUTF8Bytes(b, i, 4)) {
                    return false;
                }
                i += 4;
                continue;
            }
            if ((currentByte & 0xFE) == 252) {
                if (!StaticUtils.hasExpectedSubsequentUTF8Bytes(b, i, 5)) {
                    return false;
                }
                i += 5;
                continue;
            }
            return false;
        }
        return true;
    }

    private static boolean hasExpectedSubsequentUTF8Bytes(@NotNull byte[] b, int p, int n) {
        if (b.length < p + n) {
            return false;
        }
        for (int i = 0; i < n; ++i) {
            if ((b[p + i] & 0xC0) == 128) continue;
            return false;
        }
        return true;
    }

    @NotNull
    public static String toUTF8String(@NotNull byte[] b) {
        try {
            return new String(b, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Debug.debugException(e);
            return new String(b);
        }
    }

    @NotNull
    public static String toUTF8String(@NotNull byte[] b, int offset, int length) {
        try {
            return new String(b, offset, length, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Debug.debugException(e);
            return new String(b, offset, length);
        }
    }

    @Nullable
    public static String toInitialLowerCase(@Nullable String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        if (s.length() == 1) {
            return StaticUtils.toLowerCase(s);
        }
        char c = s.charAt(0);
        if (c >= 'A' && c <= 'Z' || c < ' ' || c > '~') {
            StringBuilder b = new StringBuilder(s);
            b.setCharAt(0, Character.toLowerCase(c));
            return b.toString();
        }
        return s;
    }

    @Nullable
    public static String toLowerCase(@Nullable String s) {
        if (s == null) {
            return null;
        }
        int length = s.length();
        char[] charArray = s.toCharArray();
        block28: for (int i = 0; i < length; ++i) {
            switch (charArray[i]) {
                case 'A': {
                    charArray[i] = 97;
                    continue block28;
                }
                case 'B': {
                    charArray[i] = 98;
                    continue block28;
                }
                case 'C': {
                    charArray[i] = 99;
                    continue block28;
                }
                case 'D': {
                    charArray[i] = 100;
                    continue block28;
                }
                case 'E': {
                    charArray[i] = 101;
                    continue block28;
                }
                case 'F': {
                    charArray[i] = 102;
                    continue block28;
                }
                case 'G': {
                    charArray[i] = 103;
                    continue block28;
                }
                case 'H': {
                    charArray[i] = 104;
                    continue block28;
                }
                case 'I': {
                    charArray[i] = 105;
                    continue block28;
                }
                case 'J': {
                    charArray[i] = 106;
                    continue block28;
                }
                case 'K': {
                    charArray[i] = 107;
                    continue block28;
                }
                case 'L': {
                    charArray[i] = 108;
                    continue block28;
                }
                case 'M': {
                    charArray[i] = 109;
                    continue block28;
                }
                case 'N': {
                    charArray[i] = 110;
                    continue block28;
                }
                case 'O': {
                    charArray[i] = 111;
                    continue block28;
                }
                case 'P': {
                    charArray[i] = 112;
                    continue block28;
                }
                case 'Q': {
                    charArray[i] = 113;
                    continue block28;
                }
                case 'R': {
                    charArray[i] = 114;
                    continue block28;
                }
                case 'S': {
                    charArray[i] = 115;
                    continue block28;
                }
                case 'T': {
                    charArray[i] = 116;
                    continue block28;
                }
                case 'U': {
                    charArray[i] = 117;
                    continue block28;
                }
                case 'V': {
                    charArray[i] = 118;
                    continue block28;
                }
                case 'W': {
                    charArray[i] = 119;
                    continue block28;
                }
                case 'X': {
                    charArray[i] = 120;
                    continue block28;
                }
                case 'Y': {
                    charArray[i] = 121;
                    continue block28;
                }
                case 'Z': {
                    charArray[i] = 122;
                    continue block28;
                }
                default: {
                    if (charArray[i] <= '\u007f') continue block28;
                    return s.toLowerCase();
                }
            }
        }
        return new String(charArray);
    }

    @Nullable
    public static String toUpperCase(@Nullable String s) {
        if (s == null) {
            return null;
        }
        int length = s.length();
        char[] charArray = s.toCharArray();
        block28: for (int i = 0; i < length; ++i) {
            switch (charArray[i]) {
                case 'a': {
                    charArray[i] = 65;
                    continue block28;
                }
                case 'b': {
                    charArray[i] = 66;
                    continue block28;
                }
                case 'c': {
                    charArray[i] = 67;
                    continue block28;
                }
                case 'd': {
                    charArray[i] = 68;
                    continue block28;
                }
                case 'e': {
                    charArray[i] = 69;
                    continue block28;
                }
                case 'f': {
                    charArray[i] = 70;
                    continue block28;
                }
                case 'g': {
                    charArray[i] = 71;
                    continue block28;
                }
                case 'h': {
                    charArray[i] = 72;
                    continue block28;
                }
                case 'i': {
                    charArray[i] = 73;
                    continue block28;
                }
                case 'j': {
                    charArray[i] = 74;
                    continue block28;
                }
                case 'k': {
                    charArray[i] = 75;
                    continue block28;
                }
                case 'l': {
                    charArray[i] = 76;
                    continue block28;
                }
                case 'm': {
                    charArray[i] = 77;
                    continue block28;
                }
                case 'n': {
                    charArray[i] = 78;
                    continue block28;
                }
                case 'o': {
                    charArray[i] = 79;
                    continue block28;
                }
                case 'p': {
                    charArray[i] = 80;
                    continue block28;
                }
                case 'q': {
                    charArray[i] = 81;
                    continue block28;
                }
                case 'r': {
                    charArray[i] = 82;
                    continue block28;
                }
                case 's': {
                    charArray[i] = 83;
                    continue block28;
                }
                case 't': {
                    charArray[i] = 84;
                    continue block28;
                }
                case 'u': {
                    charArray[i] = 85;
                    continue block28;
                }
                case 'v': {
                    charArray[i] = 86;
                    continue block28;
                }
                case 'w': {
                    charArray[i] = 87;
                    continue block28;
                }
                case 'x': {
                    charArray[i] = 88;
                    continue block28;
                }
                case 'y': {
                    charArray[i] = 89;
                    continue block28;
                }
                case 'z': {
                    charArray[i] = 90;
                    continue block28;
                }
                default: {
                    if (charArray[i] <= '\u007f') continue block28;
                    return s.toUpperCase();
                }
            }
        }
        return new String(charArray);
    }

    public static boolean isHex(char c) {
        switch (c) {
            case '0': 
            case '1': 
            case '2': 
            case '3': 
            case '4': 
            case '5': 
            case '6': 
            case '7': 
            case '8': 
            case '9': 
            case 'A': 
            case 'B': 
            case 'C': 
            case 'D': 
            case 'E': 
            case 'F': 
            case 'a': 
            case 'b': 
            case 'c': 
            case 'd': 
            case 'e': 
            case 'f': {
                return true;
            }
        }
        return false;
    }

    @NotNull
    public static String toHex(byte b) {
        StringBuilder buffer = new StringBuilder(2);
        StaticUtils.toHex(b, buffer);
        return buffer.toString();
    }

    public static void toHex(byte b, @NotNull StringBuilder buffer) {
        switch (b & 0xF0) {
            case 0: {
                buffer.append('0');
                break;
            }
            case 16: {
                buffer.append('1');
                break;
            }
            case 32: {
                buffer.append('2');
                break;
            }
            case 48: {
                buffer.append('3');
                break;
            }
            case 64: {
                buffer.append('4');
                break;
            }
            case 80: {
                buffer.append('5');
                break;
            }
            case 96: {
                buffer.append('6');
                break;
            }
            case 112: {
                buffer.append('7');
                break;
            }
            case 128: {
                buffer.append('8');
                break;
            }
            case 144: {
                buffer.append('9');
                break;
            }
            case 160: {
                buffer.append('a');
                break;
            }
            case 176: {
                buffer.append('b');
                break;
            }
            case 192: {
                buffer.append('c');
                break;
            }
            case 208: {
                buffer.append('d');
                break;
            }
            case 224: {
                buffer.append('e');
                break;
            }
            case 240: {
                buffer.append('f');
            }
        }
        switch (b & 0xF) {
            case 0: {
                buffer.append('0');
                break;
            }
            case 1: {
                buffer.append('1');
                break;
            }
            case 2: {
                buffer.append('2');
                break;
            }
            case 3: {
                buffer.append('3');
                break;
            }
            case 4: {
                buffer.append('4');
                break;
            }
            case 5: {
                buffer.append('5');
                break;
            }
            case 6: {
                buffer.append('6');
                break;
            }
            case 7: {
                buffer.append('7');
                break;
            }
            case 8: {
                buffer.append('8');
                break;
            }
            case 9: {
                buffer.append('9');
                break;
            }
            case 10: {
                buffer.append('a');
                break;
            }
            case 11: {
                buffer.append('b');
                break;
            }
            case 12: {
                buffer.append('c');
                break;
            }
            case 13: {
                buffer.append('d');
                break;
            }
            case 14: {
                buffer.append('e');
                break;
            }
            case 15: {
                buffer.append('f');
            }
        }
    }

    @NotNull
    public static String toHex(@NotNull byte[] b) {
        Validator.ensureNotNull(b);
        StringBuilder buffer = new StringBuilder(2 * b.length);
        StaticUtils.toHex(b, buffer);
        return buffer.toString();
    }

    public static void toHex(@NotNull byte[] b, @NotNull StringBuilder buffer) {
        StaticUtils.toHex(b, null, buffer);
    }

    public static void toHex(@NotNull byte[] b, @Nullable String delimiter, @NotNull StringBuilder buffer) {
        boolean first = true;
        for (byte bt : b) {
            if (first) {
                first = false;
            } else if (delimiter != null) {
                buffer.append(delimiter);
            }
            StaticUtils.toHex(bt, buffer);
        }
    }

    @NotNull
    public static String toHexPlusASCII(@NotNull byte[] array, int indent) {
        StringBuilder buffer = new StringBuilder();
        StaticUtils.toHexPlusASCII(array, indent, buffer);
        return buffer.toString();
    }

    public static void toHexPlusASCII(@Nullable byte[] array, int indent, @NotNull StringBuilder buffer) {
        if (array == null || array.length == 0) {
            return;
        }
        for (int i = 0; i < indent; ++i) {
            buffer.append(' ');
        }
        int pos = 0;
        int startPos = 0;
        while (pos < array.length) {
            int i;
            StaticUtils.toHex(array[pos++], buffer);
            buffer.append(' ');
            if (pos % 16 != 0) continue;
            buffer.append("  ");
            for (i = startPos; i < pos; ++i) {
                if (array[i] < 32 || array[i] > 126) {
                    buffer.append(' ');
                    continue;
                }
                buffer.append((char)array[i]);
            }
            buffer.append(EOL);
            startPos = pos;
            if (pos >= array.length) continue;
            for (i = 0; i < indent; ++i) {
                buffer.append(' ');
            }
        }
        if (array.length % 16 != 0) {
            int i;
            int missingBytes = 16 - array.length % 16;
            for (i = 0; i < missingBytes; ++i) {
                buffer.append("   ");
            }
            buffer.append("  ");
            for (i = startPos; i < array.length; ++i) {
                if (array[i] < 32 || array[i] > 126) {
                    buffer.append(' ');
                    continue;
                }
                buffer.append((char)array[i]);
            }
            buffer.append(EOL);
        }
    }

    @NotNull
    public static byte[] fromHex(@NotNull String hexString) throws ParseException {
        if (hexString.length() % 2 != 0) {
            throw new ParseException(UtilityMessages.ERR_FROM_HEX_ODD_NUMBER_OF_CHARACTERS.get(hexString.length()), hexString.length());
        }
        byte[] decodedBytes = new byte[hexString.length() / 2];
        int i = 0;
        int j = 0;
        while (i < decodedBytes.length) {
            switch (hexString.charAt(j)) {
                case '0': {
                    break;
                }
                case '1': {
                    decodedBytes[i] = 16;
                    break;
                }
                case '2': {
                    decodedBytes[i] = 32;
                    break;
                }
                case '3': {
                    decodedBytes[i] = 48;
                    break;
                }
                case '4': {
                    decodedBytes[i] = 64;
                    break;
                }
                case '5': {
                    decodedBytes[i] = 80;
                    break;
                }
                case '6': {
                    decodedBytes[i] = 96;
                    break;
                }
                case '7': {
                    decodedBytes[i] = 112;
                    break;
                }
                case '8': {
                    decodedBytes[i] = -128;
                    break;
                }
                case '9': {
                    decodedBytes[i] = -112;
                    break;
                }
                case 'A': 
                case 'a': {
                    decodedBytes[i] = -96;
                    break;
                }
                case 'B': 
                case 'b': {
                    decodedBytes[i] = -80;
                    break;
                }
                case 'C': 
                case 'c': {
                    decodedBytes[i] = -64;
                    break;
                }
                case 'D': 
                case 'd': {
                    decodedBytes[i] = -48;
                    break;
                }
                case 'E': 
                case 'e': {
                    decodedBytes[i] = -32;
                    break;
                }
                case 'F': 
                case 'f': {
                    decodedBytes[i] = -16;
                    break;
                }
                default: {
                    throw new ParseException(UtilityMessages.ERR_FROM_HEX_NON_HEX_CHARACTER.get(j), j);
                }
            }
            switch (hexString.charAt(j + 1)) {
                case '0': {
                    break;
                }
                case '1': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 1);
                    break;
                }
                case '2': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 2);
                    break;
                }
                case '3': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 3);
                    break;
                }
                case '4': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 4);
                    break;
                }
                case '5': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 5);
                    break;
                }
                case '6': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 6);
                    break;
                }
                case '7': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 7);
                    break;
                }
                case '8': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 8);
                    break;
                }
                case '9': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 9);
                    break;
                }
                case 'A': 
                case 'a': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 0xA);
                    break;
                }
                case 'B': 
                case 'b': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 0xB);
                    break;
                }
                case 'C': 
                case 'c': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 0xC);
                    break;
                }
                case 'D': 
                case 'd': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 0xD);
                    break;
                }
                case 'E': 
                case 'e': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 0xE);
                    break;
                }
                case 'F': 
                case 'f': {
                    int n = i;
                    decodedBytes[n] = (byte)(decodedBytes[n] | 0xF);
                    break;
                }
                default: {
                    throw new ParseException(UtilityMessages.ERR_FROM_HEX_NON_HEX_CHARACTER.get(j + 1), j + 1);
                }
            }
            ++i;
            j += 2;
        }
        return decodedBytes;
    }

    public static void hexEncode(char c, @NotNull StringBuilder buffer) {
        byte[] charBytes = c <= '\u007f' ? new byte[]{(byte)(c & 0x7F)} : StaticUtils.getBytes(String.valueOf(c));
        for (byte b : charBytes) {
            buffer.append('\\');
            StaticUtils.toHex(b, buffer);
        }
    }

    public static void hexEncode(int codePoint, @NotNull StringBuilder buffer) {
        byte[] charBytes;
        for (byte b : charBytes = StaticUtils.getBytes(new String(new int[]{codePoint}, 0, 1))) {
            buffer.append('\\');
            StaticUtils.toHex(b, buffer);
        }
    }

    public static void byteArrayToCode(@NotNull byte[] array, @NotNull StringBuilder buffer) {
        buffer.append("new byte[] {");
        for (int i = 0; i < array.length; ++i) {
            if (i > 0) {
                buffer.append(',');
            }
            buffer.append(" (byte) 0x");
            StaticUtils.toHex(array[i], buffer);
        }
        buffer.append(" }");
    }

    @NotNull
    public static String getStackTrace(@NotNull Throwable t2) {
        StringBuilder buffer = new StringBuilder();
        StaticUtils.getStackTrace(t2, buffer);
        return buffer.toString();
    }

    public static void getStackTrace(@NotNull Throwable t2, @NotNull StringBuilder buffer) {
        buffer.append(StaticUtils.getUnqualifiedClassName(t2.getClass()));
        buffer.append('(');
        String message = t2.getMessage();
        if (message != null) {
            buffer.append("message='");
            buffer.append(message);
            buffer.append("', ");
        }
        buffer.append("trace='");
        StaticUtils.getStackTrace(t2.getStackTrace(), buffer);
        buffer.append('\'');
        Throwable cause = t2.getCause();
        if (cause != null) {
            buffer.append(", cause=");
            StaticUtils.getStackTrace(cause, buffer);
        }
        String ldapSDKVersionString = ", ldapSDKVersion=6.0.3, revision=405ee52a554f9867e81d4598a5b2f97beabeb29a";
        if (buffer.indexOf(", ldapSDKVersion=6.0.3, revision=405ee52a554f9867e81d4598a5b2f97beabeb29a") < 0) {
            buffer.append(", ldapSDKVersion=6.0.3, revision=405ee52a554f9867e81d4598a5b2f97beabeb29a");
        }
        buffer.append(')');
    }

    @NotNull
    public static String getStackTrace(@NotNull StackTraceElement[] elements) {
        StringBuilder buffer = new StringBuilder();
        StaticUtils.getStackTrace(elements, buffer);
        return buffer.toString();
    }

    public static void getStackTrace(@NotNull StackTraceElement[] elements, @NotNull StringBuilder buffer) {
        StaticUtils.getStackTrace(elements, buffer, -1);
    }

    public static void getStackTrace(@NotNull StackTraceElement[] elements, @NotNull StringBuilder buffer, int maxPreSDKFrames) {
        boolean sdkElementFound = false;
        int numPreSDKElementsFound = 0;
        for (int i = 0; i < elements.length; ++i) {
            if (i > 0) {
                buffer.append(" / ");
            }
            if (elements[i].getClassName().startsWith("com.unboundid.")) {
                sdkElementFound = true;
            } else if (sdkElementFound) {
                if (maxPreSDKFrames >= 0 && numPreSDKElementsFound >= maxPreSDKFrames) {
                    buffer.append("...");
                    return;
                }
                ++numPreSDKElementsFound;
            }
            buffer.append(elements[i].getMethodName());
            buffer.append('(');
            buffer.append(elements[i].getFileName());
            int lineNumber = elements[i].getLineNumber();
            if (lineNumber > 0) {
                buffer.append(':');
                buffer.append(lineNumber);
            } else if (elements[i].isNativeMethod()) {
                buffer.append(":native");
            } else {
                buffer.append(":unknown");
            }
            buffer.append(')');
        }
    }

    @NotNull
    public static String getExceptionMessage(@NotNull Throwable t2) {
        boolean includeCause = Boolean.getBoolean("com.unboundid.ldap.sdk.debug.includeCauseInExceptionMessages");
        boolean includeStackTrace = Boolean.getBoolean("com.unboundid.ldap.sdk.debug.includeStackTraceInExceptionMessages");
        return StaticUtils.getExceptionMessage(t2, includeCause, includeStackTrace);
    }

    @NotNull
    public static String getExceptionMessage(@Nullable Throwable t2, boolean includeCause, boolean includeStackTrace) {
        if (t2 == null) {
            return UtilityMessages.ERR_NO_EXCEPTION.get();
        }
        StringBuilder buffer = new StringBuilder();
        if (t2 instanceof LDAPSDKException) {
            buffer.append(((LDAPSDKException)t2).getExceptionMessage());
        } else if (t2 instanceof LDAPSDKRuntimeException) {
            buffer.append(((LDAPSDKRuntimeException)t2).getExceptionMessage());
        } else if (t2 instanceof NullPointerException) {
            buffer.append("NullPointerException(");
            StaticUtils.getStackTrace(t2.getStackTrace(), buffer, 3);
            buffer.append(')');
        } else if (t2.getMessage() == null || t2.getMessage().isEmpty() || t2.getMessage().equalsIgnoreCase("null")) {
            StaticUtils.getStackTrace(t2, buffer);
        } else {
            Throwable cause;
            buffer.append(t2.getClass().getSimpleName());
            buffer.append('(');
            buffer.append(t2.getMessage());
            buffer.append(')');
            if (includeStackTrace) {
                buffer.append(" trace=");
                StaticUtils.getStackTrace(t2, buffer);
            } else if (includeCause && (cause = t2.getCause()) != null) {
                buffer.append(" caused by ");
                buffer.append(StaticUtils.getExceptionMessage(cause));
            }
        }
        String ldapSDKVersionString = ", ldapSDKVersion=6.0.3, revision=405ee52a554f9867e81d4598a5b2f97beabeb29a";
        if (buffer.indexOf(", ldapSDKVersion=6.0.3, revision=405ee52a554f9867e81d4598a5b2f97beabeb29a") < 0) {
            buffer.append(", ldapSDKVersion=6.0.3, revision=405ee52a554f9867e81d4598a5b2f97beabeb29a");
        }
        return buffer.toString();
    }

    @NotNull
    public static String getUnqualifiedClassName(@NotNull Class<?> c) {
        String className = c.getName();
        int lastPeriodPos = className.lastIndexOf(46);
        if (lastPeriodPos > 0) {
            return className.substring(lastPeriodPos + 1);
        }
        return className;
    }

    @NotNull
    public static TimeZone getUTCTimeZone() {
        return UTC_TIME_ZONE;
    }

    @NotNull
    public static String encodeGeneralizedTime(long timestamp) {
        return StaticUtils.encodeGeneralizedTime(new Date(timestamp));
    }

    @NotNull
    public static String encodeGeneralizedTime(@NotNull Date d) {
        SimpleDateFormat dateFormat = GENERALIZED_TIME_FORMATTERS.get();
        if (dateFormat == null) {
            dateFormat = new SimpleDateFormat("yyyyMMddHHmmss.SSS'Z'");
            dateFormat.setTimeZone(UTC_TIME_ZONE);
            GENERALIZED_TIME_FORMATTERS.set(dateFormat);
        }
        return dateFormat.format(d);
    }

    @NotNull
    public static Date decodeGeneralizedTime(@NotNull String t2) throws ParseException {
        String formatStr;
        String trimmedTimestamp;
        String subSecFormatStr;
        int tzPos;
        TimeZone tz;
        Validator.ensureNotNull(t2);
        if (t2.endsWith("Z")) {
            tz = TimeZone.getTimeZone("UTC");
            tzPos = t2.length() - 1;
        } else {
            tzPos = t2.lastIndexOf(45);
            if (tzPos < 0 && (tzPos = t2.lastIndexOf(43)) < 0) {
                throw new ParseException(UtilityMessages.ERR_GENTIME_DECODE_CANNOT_PARSE_TZ.get(t2), 0);
            }
            tz = TimeZone.getTimeZone("GMT" + t2.substring(tzPos));
            if (tz.getRawOffset() == 0 && !t2.endsWith("+0000") && !t2.endsWith("-0000")) {
                throw new ParseException(UtilityMessages.ERR_GENTIME_DECODE_CANNOT_PARSE_TZ.get(t2), tzPos);
            }
        }
        int periodPos = t2.lastIndexOf(46, tzPos);
        if (periodPos > 0) {
            int subSecondLength = tzPos - periodPos - 1;
            switch (subSecondLength) {
                case 0: {
                    subSecFormatStr = "";
                    trimmedTimestamp = t2.substring(0, periodPos);
                    break;
                }
                case 1: {
                    subSecFormatStr = ".SSS";
                    trimmedTimestamp = t2.substring(0, periodPos + 2) + "00";
                    break;
                }
                case 2: {
                    subSecFormatStr = ".SSS";
                    trimmedTimestamp = t2.substring(0, periodPos + 3) + '0';
                    break;
                }
                default: {
                    subSecFormatStr = ".SSS";
                    trimmedTimestamp = t2.substring(0, periodPos + 4);
                    break;
                }
            }
        } else {
            subSecFormatStr = "";
            periodPos = tzPos;
            trimmedTimestamp = t2.substring(0, tzPos);
        }
        switch (periodPos) {
            case 10: {
                formatStr = "yyyyMMddHH" + subSecFormatStr;
                break;
            }
            case 12: {
                formatStr = "yyyyMMddHHmm" + subSecFormatStr;
                break;
            }
            case 14: {
                formatStr = "yyyyMMddHHmmss" + subSecFormatStr;
                break;
            }
            default: {
                throw new ParseException(UtilityMessages.ERR_GENTIME_CANNOT_PARSE_INVALID_LENGTH.get(t2), periodPos);
            }
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat(formatStr);
        dateFormat.setTimeZone(tz);
        dateFormat.setLenient(false);
        return dateFormat.parse(trimmedTimestamp);
    }

    @NotNull
    public static String encodeRFC3339Time(long timestamp) {
        return StaticUtils.encodeRFC3339Time(new Date(timestamp));
    }

    @NotNull
    public static String encodeRFC3339Time(@NotNull Date d) {
        SimpleDateFormat dateFormat = RFC_3339_TIME_FORMATTERS.get();
        if (dateFormat == null) {
            dateFormat = new SimpleDateFormat("yyyy'-'MM'-'dd'T'HH':'mm':'ss.SSS'Z'");
            dateFormat.setTimeZone(UTC_TIME_ZONE);
            RFC_3339_TIME_FORMATTERS.set(dateFormat);
        }
        return dateFormat.format(d);
    }

    @NotNull
    public static Date decodeRFC3339Time(@NotNull String timestamp) throws ParseException {
        TimeZone timeZone;
        if (timestamp.length() < 20) {
            throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_TOO_SHORT.get(timestamp), 0);
        }
        int year = StaticUtils.parseRFC3339Number(timestamp, 0, 4);
        StaticUtils.validateRFC3339TimestampSeparatorCharacter(timestamp, 4, '-');
        int month = StaticUtils.parseRFC3339Number(timestamp, 5, 2);
        StaticUtils.validateRFC3339TimestampSeparatorCharacter(timestamp, 7, '-');
        int day = StaticUtils.parseRFC3339Number(timestamp, 8, 2);
        StaticUtils.validateRFC3339TimestampSeparatorCharacter(timestamp, 10, 'T');
        int hour = StaticUtils.parseRFC3339Number(timestamp, 11, 2);
        StaticUtils.validateRFC3339TimestampSeparatorCharacter(timestamp, 13, ':');
        int minute = StaticUtils.parseRFC3339Number(timestamp, 14, 2);
        StaticUtils.validateRFC3339TimestampSeparatorCharacter(timestamp, 16, ':');
        int second = StaticUtils.parseRFC3339Number(timestamp, 17, 2);
        switch (month) {
            case 1: 
            case 3: 
            case 5: 
            case 7: 
            case 8: 
            case 10: 
            case 12: {
                if (day >= 1 && day <= 31) break;
                throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_INVALID_DAY_FOR_MONTH.get(timestamp, day, month), 8);
            }
            case 4: 
            case 6: 
            case 9: 
            case 11: {
                if (day >= 1 && day <= 30) break;
                throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_INVALID_DAY_FOR_MONTH.get(timestamp, day, month), 8);
            }
            case 2: {
                if (day >= 1 && day <= 29) break;
                throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_INVALID_DAY_FOR_MONTH.get(timestamp, day, month), 8);
            }
            default: {
                throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_INVALID_MONTH.get(timestamp, month), 5);
            }
        }
        if (hour < 0 || hour > 23) {
            throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_INVALID_HOUR.get(timestamp, hour), 11);
        }
        if (minute < 0 || minute > 59) {
            throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_INVALID_MINUTE.get(timestamp, minute), 14);
        }
        if (second < 0 || second > 60) {
            throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_INVALID_SECOND.get(timestamp, second), 17);
        }
        int milliseconds = 0;
        int timeZoneStartPos = -1;
        if (timestamp.charAt(19) == '.') {
            int numDigits = 0;
            StringBuilder subSecondString = new StringBuilder(3);
            for (int pos = 20; pos < timestamp.length(); ++pos) {
                char c = timestamp.charAt(pos);
                switch (c) {
                    case '0': {
                        ++numDigits;
                        if (subSecondString.length() <= 0) break;
                        subSecondString.append(c);
                        break;
                    }
                    case '1': 
                    case '2': 
                    case '3': 
                    case '4': 
                    case '5': 
                    case '6': 
                    case '7': 
                    case '8': 
                    case '9': {
                        ++numDigits;
                        subSecondString.append(c);
                        break;
                    }
                    case '+': 
                    case '-': 
                    case 'Z': {
                        timeZoneStartPos = pos;
                        break;
                    }
                    default: {
                        throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_INVALID_SUB_SECOND_CHAR.get(timestamp, Character.valueOf(c), pos), pos);
                    }
                }
                if (timeZoneStartPos > 0) break;
                if (numDigits <= 3) continue;
                throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_TOO_MANY_SUB_SECOND_DIGITS.get(timestamp), 20);
            }
            if (timeZoneStartPos < 0) {
                throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_MISSING_TIME_ZONE_AFTER_SUB_SECOND.get(timestamp), timestamp.length() - 1);
            }
            if (numDigits == 0) {
                throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_NO_SUB_SECOND_DIGITS.get(timestamp), 19);
            }
            if (subSecondString.length() == 0) {
                subSecondString.append('0');
            }
            milliseconds = Integer.parseInt(subSecondString.toString());
            if (numDigits == 1) {
                milliseconds *= 100;
            } else if (numDigits == 2) {
                milliseconds *= 10;
            }
        } else {
            timeZoneStartPos = 19;
        }
        if (timestamp.substring(timeZoneStartPos).equals("Z")) {
            timeZone = UTC_TIME_ZONE;
        } else {
            if (timestamp.length() - timeZoneStartPos != 6) {
                throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_INVALID_TZ.get(timestamp), timeZoneStartPos);
            }
            char firstChar = timestamp.charAt(timeZoneStartPos);
            if (firstChar != '+' && firstChar != '-') {
                throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_INVALID_TZ.get(timestamp), timeZoneStartPos);
            }
            int timeZoneHourOffset = StaticUtils.parseRFC3339Number(timestamp, timeZoneStartPos + 1, 2);
            if (timeZoneHourOffset < 0 || timeZoneHourOffset > 23) {
                throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_INVALID_TZ.get(timestamp), timeZoneStartPos);
            }
            if (timestamp.charAt(timeZoneStartPos + 3) != ':') {
                throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_INVALID_TZ.get(timestamp), timeZoneStartPos);
            }
            int timeZoneMinuteOffset = StaticUtils.parseRFC3339Number(timestamp, timeZoneStartPos + 4, 2);
            if (timeZoneMinuteOffset < 0 || timeZoneMinuteOffset > 59) {
                throw new ParseException(UtilityMessages.ERR_RFC_3339_TIME_INVALID_TZ.get(timestamp), timeZoneStartPos);
            }
            timeZone = TimeZone.getTimeZone("GMT" + timestamp.substring(timeZoneStartPos));
        }
        GregorianCalendar calendar = new GregorianCalendar(year, month - 1, day, hour, minute, second);
        calendar.set(14, milliseconds);
        calendar.setTimeZone(timeZone);
        return calendar.getTime();
    }

    private static void validateRFC3339TimestampSeparatorCharacter(@NotNull String timestamp, int pos, char expectedChar) throws ParseException {
        if (timestamp.charAt(pos) != expectedChar) {
            throw new ParseException(UtilityMessages.ERR_RFC_3339_INVALID_SEPARATOR.get(timestamp, Character.valueOf(timestamp.charAt(pos)), pos, Character.valueOf(expectedChar)), pos);
        }
    }

    private static int parseRFC3339Number(@NotNull String timestamp, int pos, int numDigits) throws ParseException {
        int value = 0;
        block12: for (int i = 0; i < numDigits; ++i) {
            value *= 10;
            switch (timestamp.charAt(pos + i)) {
                case '0': {
                    continue block12;
                }
                case '1': {
                    ++value;
                    continue block12;
                }
                case '2': {
                    value += 2;
                    continue block12;
                }
                case '3': {
                    value += 3;
                    continue block12;
                }
                case '4': {
                    value += 4;
                    continue block12;
                }
                case '5': {
                    value += 5;
                    continue block12;
                }
                case '6': {
                    value += 6;
                    continue block12;
                }
                case '7': {
                    value += 7;
                    continue block12;
                }
                case '8': {
                    value += 8;
                    continue block12;
                }
                case '9': {
                    value += 9;
                    continue block12;
                }
                default: {
                    throw new ParseException(UtilityMessages.ERR_RFC_3339_INVALID_DIGIT.get(timestamp, Character.valueOf(timestamp.charAt(pos + i)), pos + i), pos + i);
                }
            }
        }
        return value;
    }

    @NotNull
    public static String trimLeading(@NotNull String s) {
        int nonSpacePos;
        Validator.ensureNotNull(s);
        int length = s.length();
        for (nonSpacePos = 0; nonSpacePos < length && s.charAt(nonSpacePos) == ' '; ++nonSpacePos) {
        }
        if (nonSpacePos == 0) {
            return s;
        }
        if (nonSpacePos >= length) {
            return "";
        }
        return s.substring(nonSpacePos, length);
    }

    @NotNull
    public static String trimTrailing(@NotNull String s) {
        int lastPos;
        int nonSpacePos;
        Validator.ensureNotNull(s);
        for (nonSpacePos = lastPos = s.length() - 1; nonSpacePos >= 0 && s.charAt(nonSpacePos) == ' '; --nonSpacePos) {
        }
        if (nonSpacePos < 0) {
            return "";
        }
        if (nonSpacePos == lastPos) {
            return s;
        }
        return s.substring(0, nonSpacePos + 1);
    }

    @NotNull
    public static List<String> wrapLine(@NotNull String line, int maxWidth) {
        return StaticUtils.wrapLine(line, maxWidth, maxWidth);
    }

    @NotNull
    public static List<String> wrapLine(@NotNull String line, int maxFirstLineWidth, int maxSubsequentLineWidth) {
        ArrayList<String> lineList;
        block9: {
            String s;
            int breakPos;
            if (maxFirstLineWidth > 0) {
                Validator.ensureTrue(maxSubsequentLineWidth > 0);
            }
            if ((breakPos = line.indexOf(10)) >= 0) {
                ArrayList<String> lineList2 = new ArrayList<String>(10);
                StringTokenizer tokenizer = new StringTokenizer(line, EOL_CR_LF);
                while (tokenizer.hasMoreTokens()) {
                    lineList2.addAll(StaticUtils.wrapLine(tokenizer.nextToken(), maxFirstLineWidth, maxSubsequentLineWidth));
                }
                return lineList2;
            }
            int length = line.length();
            if (maxFirstLineWidth <= 0 || length < maxFirstLineWidth) {
                return Collections.singletonList(line);
            }
            int wrapPos = maxFirstLineWidth;
            int lastWrapPos = 0;
            lineList = new ArrayList<String>(5);
            do {
                int spacePos;
                if ((spacePos = line.lastIndexOf(32, wrapPos)) > lastWrapPos) {
                    s = StaticUtils.trimTrailing(line.substring(lastWrapPos, spacePos));
                    if (!s.isEmpty()) {
                        lineList.add(s);
                    }
                    wrapPos = spacePos;
                } else {
                    lineList.add(line.substring(lastWrapPos, wrapPos));
                }
                while (wrapPos < length && line.charAt(wrapPos) == ' ') {
                    ++wrapPos;
                }
                lastWrapPos = wrapPos;
            } while ((wrapPos += maxSubsequentLineWidth) < length);
            if (lastWrapPos >= length) break block9;
            s = line.substring(lastWrapPos);
            lineList.add(s);
        }
        return lineList;
    }

    @NotNull
    public static String cleanExampleCommandLineArgument(@NotNull String s) {
        return ExampleCommandLineArgument.getCleanArgument(s).getLocalForm();
    }

    @NotNull
    public static String concatenateStrings(@NotNull String ... a) {
        return StaticUtils.concatenateStrings(null, null, "  ", null, null, a);
    }

    @NotNull
    public static String concatenateStrings(@NotNull List<String> l) {
        return StaticUtils.concatenateStrings(null, null, "  ", null, null, l);
    }

    @NotNull
    public static String concatenateStrings(@Nullable String beforeList, @Nullable String beforeElement, @Nullable String betweenElements, @Nullable String afterElement, @Nullable String afterList, @NotNull String ... a) {
        return StaticUtils.concatenateStrings(beforeList, beforeElement, betweenElements, afterElement, afterList, Arrays.asList(a));
    }

    @NotNull
    public static String concatenateStrings(@Nullable String beforeList, @Nullable String beforeElement, @Nullable String betweenElements, @Nullable String afterElement, @Nullable String afterList, @NotNull List<String> l) {
        Validator.ensureNotNull(l);
        StringBuilder buffer = new StringBuilder();
        if (beforeList != null) {
            buffer.append(beforeList);
        }
        Iterator<String> iterator2 = l.iterator();
        while (iterator2.hasNext()) {
            if (beforeElement != null) {
                buffer.append(beforeElement);
            }
            buffer.append(iterator2.next());
            if (afterElement != null) {
                buffer.append(afterElement);
            }
            if (betweenElements == null || !iterator2.hasNext()) continue;
            buffer.append(betweenElements);
        }
        if (afterList != null) {
            buffer.append(afterList);
        }
        return buffer.toString();
    }

    @NotNull
    public static String secondsToHumanReadableDuration(long s) {
        return StaticUtils.millisToHumanReadableDuration(s * 1000L);
    }

    @NotNull
    public static String millisToHumanReadableDuration(long m) {
        long numMinutes;
        long numHours;
        StringBuilder buffer = new StringBuilder();
        long numMillis = m;
        long numDays = numMillis / 86400000L;
        if (numDays > 0L) {
            numMillis -= numDays * 86400000L;
            if (numDays == 1L) {
                buffer.append(UtilityMessages.INFO_NUM_DAYS_SINGULAR.get(numDays));
            } else {
                buffer.append(UtilityMessages.INFO_NUM_DAYS_PLURAL.get(numDays));
            }
        }
        if ((numHours = numMillis / 3600000L) > 0L) {
            numMillis -= numHours * 3600000L;
            if (buffer.length() > 0) {
                buffer.append(", ");
            }
            if (numHours == 1L) {
                buffer.append(UtilityMessages.INFO_NUM_HOURS_SINGULAR.get(numHours));
            } else {
                buffer.append(UtilityMessages.INFO_NUM_HOURS_PLURAL.get(numHours));
            }
        }
        if ((numMinutes = numMillis / 60000L) > 0L) {
            numMillis -= numMinutes * 60000L;
            if (buffer.length() > 0) {
                buffer.append(", ");
            }
            if (numMinutes == 1L) {
                buffer.append(UtilityMessages.INFO_NUM_MINUTES_SINGULAR.get(numMinutes));
            } else {
                buffer.append(UtilityMessages.INFO_NUM_MINUTES_PLURAL.get(numMinutes));
            }
        }
        if (numMillis == 1000L) {
            if (buffer.length() > 0) {
                buffer.append(", ");
            }
            buffer.append(UtilityMessages.INFO_NUM_SECONDS_SINGULAR.get(1));
        } else if (numMillis > 0L || buffer.length() == 0) {
            long numSeconds;
            if (buffer.length() > 0) {
                buffer.append(", ");
            }
            if ((numMillis -= (numSeconds = numMillis / 1000L) * 1000L) % 1000L != 0L) {
                double numSecondsDouble = (double)numSeconds + (double)numMillis / 1000.0;
                DecimalFormat decimalFormat = new DecimalFormat("0.000");
                buffer.append(UtilityMessages.INFO_NUM_SECONDS_WITH_DECIMAL.get(decimalFormat.format(numSecondsDouble)));
            } else {
                buffer.append(UtilityMessages.INFO_NUM_SECONDS_PLURAL.get(numSeconds));
            }
        }
        return buffer.toString();
    }

    public static long nanosToMillis(long nanos) {
        return Math.max(0L, Math.round((double)nanos / 1000000.0));
    }

    public static long millisToNanos(long millis) {
        return Math.max(0L, millis * 1000000L);
    }

    public static boolean isNumericOID(@NotNull String s) {
        boolean digitRequired = true;
        boolean periodFound = false;
        block4: for (char c : s.toCharArray()) {
            switch (c) {
                case '0': 
                case '1': 
                case '2': 
                case '3': 
                case '4': 
                case '5': 
                case '6': 
                case '7': 
                case '8': 
                case '9': {
                    digitRequired = false;
                    continue block4;
                }
                case '.': {
                    if (digitRequired) {
                        return false;
                    }
                    digitRequired = true;
                    periodFound = true;
                    continue block4;
                }
                default: {
                    return false;
                }
            }
        }
        return periodFound && !digitRequired;
    }

    @Nullable
    public static String capitalize(@Nullable String s) {
        return StaticUtils.capitalize(s, false);
    }

    @Nullable
    public static String capitalize(@Nullable String s, boolean allWords) {
        if (s == null) {
            return null;
        }
        switch (s.length()) {
            case 0: {
                return s;
            }
            case 1: {
                return s.toUpperCase();
            }
        }
        boolean capitalize = true;
        char[] chars = s.toCharArray();
        StringBuilder buffer = new StringBuilder(chars.length);
        for (char c : chars) {
            if (Character.isWhitespace(c) || c >= '!' && c <= '.' || c >= ':' && c <= '@' || c >= '[' && c <= '`' || c >= '{' && c <= '~') {
                buffer.append(c);
                capitalize |= allWords;
                continue;
            }
            if (capitalize) {
                buffer.append(Character.toUpperCase(c));
                capitalize = false;
                continue;
            }
            buffer.append(c);
        }
        return buffer.toString();
    }

    @NotNull
    public static byte[] encodeUUID(@NotNull UUID uuid) {
        byte[] b = new byte[16];
        long mostSignificantBits = uuid.getMostSignificantBits();
        b[0] = (byte)(mostSignificantBits >> 56 & 0xFFL);
        b[1] = (byte)(mostSignificantBits >> 48 & 0xFFL);
        b[2] = (byte)(mostSignificantBits >> 40 & 0xFFL);
        b[3] = (byte)(mostSignificantBits >> 32 & 0xFFL);
        b[4] = (byte)(mostSignificantBits >> 24 & 0xFFL);
        b[5] = (byte)(mostSignificantBits >> 16 & 0xFFL);
        b[6] = (byte)(mostSignificantBits >> 8 & 0xFFL);
        b[7] = (byte)(mostSignificantBits & 0xFFL);
        long leastSignificantBits = uuid.getLeastSignificantBits();
        b[8] = (byte)(leastSignificantBits >> 56 & 0xFFL);
        b[9] = (byte)(leastSignificantBits >> 48 & 0xFFL);
        b[10] = (byte)(leastSignificantBits >> 40 & 0xFFL);
        b[11] = (byte)(leastSignificantBits >> 32 & 0xFFL);
        b[12] = (byte)(leastSignificantBits >> 24 & 0xFFL);
        b[13] = (byte)(leastSignificantBits >> 16 & 0xFFL);
        b[14] = (byte)(leastSignificantBits >> 8 & 0xFFL);
        b[15] = (byte)(leastSignificantBits & 0xFFL);
        return b;
    }

    @NotNull
    public static UUID decodeUUID(@NotNull byte[] b) throws ParseException {
        if (b.length != 16) {
            throw new ParseException(UtilityMessages.ERR_DECODE_UUID_INVALID_LENGTH.get(StaticUtils.toHex(b)), 0);
        }
        long mostSignificantBits = 0L;
        for (int i = 0; i < 8; ++i) {
            mostSignificantBits = mostSignificantBits << 8 | (long)(b[i] & 0xFF);
        }
        long leastSignificantBits = 0L;
        for (int i = 8; i < 16; ++i) {
            leastSignificantBits = leastSignificantBits << 8 | (long)(b[i] & 0xFF);
        }
        return new UUID(mostSignificantBits, leastSignificantBits);
    }

    public static boolean isWindows() {
        String osName = StaticUtils.toLowerCase(StaticUtils.getSystemProperty("os.name"));
        return osName != null && osName.contains("windows");
    }

    @NotNull
    public static String getCommandLineContinuationString() {
        if (StaticUtils.isWindows()) {
            return "^";
        }
        return "\\";
    }

    @NotNull
    public static List<String> toArgumentList(@Nullable String s) throws ParseException {
        if (s == null || s.isEmpty()) {
            return Collections.emptyList();
        }
        int quoteStartPos = -1;
        boolean inEscape = false;
        ArrayList<String> argList = new ArrayList<String>(20);
        StringBuilder currentArg = new StringBuilder();
        for (int i = 0; i < s.length(); ++i) {
            char c = s.charAt(i);
            if (inEscape) {
                currentArg.append(c);
                inEscape = false;
                continue;
            }
            if (c == '\\') {
                inEscape = true;
                continue;
            }
            if (c == '\"') {
                if (quoteStartPos >= 0) {
                    quoteStartPos = -1;
                    continue;
                }
                quoteStartPos = i;
                continue;
            }
            if (c == ' ') {
                if (quoteStartPos >= 0) {
                    currentArg.append(c);
                    continue;
                }
                if (currentArg.length() <= 0) continue;
                argList.add(currentArg.toString());
                currentArg.setLength(0);
                continue;
            }
            currentArg.append(c);
        }
        if (s.endsWith("\\") && !s.endsWith("\\\\")) {
            throw new ParseException(UtilityMessages.ERR_ARG_STRING_DANGLING_BACKSLASH.get(), s.length() - 1);
        }
        if (quoteStartPos >= 0) {
            throw new ParseException(UtilityMessages.ERR_ARG_STRING_UNMATCHED_QUOTE.get(quoteStartPos), quoteStartPos);
        }
        if (currentArg.length() > 0) {
            argList.add(currentArg.toString());
        }
        return Collections.unmodifiableList(argList);
    }

    @Nullable
    public static <T> T[] toArray(@Nullable Collection<T> collection, @NotNull Class<T> type) {
        if (collection == null) {
            return null;
        }
        Object[] array = (Object[])Array.newInstance(type, collection.size());
        return collection.toArray(array);
    }

    @Nullable
    public static <T> List<T> toList(@Nullable T[] array) {
        if (array == null) {
            return null;
        }
        ArrayList<T> l = new ArrayList<T>(array.length);
        l.addAll(Arrays.asList(array));
        return l;
    }

    @NotNull
    public static <T> List<T> toNonNullList(@Nullable T[] array) {
        if (array == null) {
            return new ArrayList(0);
        }
        ArrayList<T> l = new ArrayList<T>(array.length);
        l.addAll(Arrays.asList(array));
        return l;
    }

    public static boolean bothNullOrEqual(@Nullable Object o1, @Nullable Object o2) {
        if (o1 == null) {
            return o2 == null;
        }
        if (o2 == null) {
            return false;
        }
        return o1.equals(o2);
    }

    public static boolean bothNullOrEqualIgnoreCase(@Nullable String s1, @Nullable String s2) {
        if (s1 == null) {
            return s2 == null;
        }
        if (s2 == null) {
            return false;
        }
        return s1.equalsIgnoreCase(s2);
    }

    public static boolean stringsEqualIgnoreCaseOrderIndependent(@Nullable String[] a1, @Nullable String[] a2) {
        if (a1 == null) {
            return a2 == null;
        }
        if (a2 == null) {
            return false;
        }
        if (a1.length != a2.length) {
            return false;
        }
        if (a1.length == 1) {
            return a1[0].equalsIgnoreCase(a2[0]);
        }
        HashSet<String> s1 = new HashSet<String>(StaticUtils.computeMapCapacity(a1.length));
        for (String s : a1) {
            s1.add(StaticUtils.toLowerCase(s));
        }
        HashSet<String> s2 = new HashSet<String>(StaticUtils.computeMapCapacity(a2.length));
        for (String s : a2) {
            s2.add(StaticUtils.toLowerCase(s));
        }
        return s1.equals(s2);
    }

    public static <T> boolean arraysEqualOrderIndependent(@Nullable T[] a1, @Nullable T[] a2) {
        if (a1 == null) {
            return a2 == null;
        }
        if (a2 == null) {
            return false;
        }
        if (a1.length != a2.length) {
            return false;
        }
        if (a1.length == 1) {
            return a1[0].equals(a2[0]);
        }
        HashSet<T> s1 = new HashSet<T>(Arrays.asList(a1));
        HashSet<T> s2 = new HashSet<T>(Arrays.asList(a2));
        return s1.equals(s2);
    }

    public static int numBytesInUTF8CharacterWithFirstByte(byte b) {
        if ((b & 0x7F) == b) {
            return 1;
        }
        if ((b & 0xE0) == 192) {
            return 2;
        }
        if ((b & 0xF0) == 224) {
            return 3;
        }
        if ((b & 0xF8) == 240) {
            return 4;
        }
        return -1;
    }

    public static boolean isSensitiveToCodeAttribute(@NotNull String name) {
        String lowerBaseName = Attribute.getBaseName(name).toLowerCase();
        return TO_CODE_SENSITIVE_ATTRIBUTE_NAMES.contains(lowerBaseName);
    }

    @NotNull
    public static Set<String> getSensitiveToCodeAttributeBaseNames() {
        return TO_CODE_SENSITIVE_ATTRIBUTE_NAMES;
    }

    public static void setSensitiveToCodeAttributes(@Nullable String ... names) {
        StaticUtils.setSensitiveToCodeAttributes(StaticUtils.toList(names));
    }

    public static void setSensitiveToCodeAttributes(@Nullable Collection<String> names) {
        if (names == null || names.isEmpty()) {
            TO_CODE_SENSITIVE_ATTRIBUTE_NAMES = Collections.emptySet();
        } else {
            LinkedHashSet<String> nameSet = new LinkedHashSet<String>(names.size());
            for (String s : names) {
                nameSet.add(Attribute.getBaseName(s).toLowerCase());
            }
            TO_CODE_SENSITIVE_ATTRIBUTE_NAMES = Collections.unmodifiableSet(nameSet);
        }
    }

    @NotNull
    public static IOException createIOExceptionWithCause(@Nullable String message, @Nullable Throwable cause) {
        if (cause == null) {
            return new IOException(message);
        }
        if (message == null) {
            return new IOException(cause);
        }
        return new IOException(message, cause);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @NotNull
    public static List<String> stringToLines(@Nullable String s) {
        ArrayList<String> l = new ArrayList<String>(10);
        if (s == null) {
            return l;
        }
        BufferedReader reader = new BufferedReader(new StringReader(s));
        try {
            while (true) {
                String line;
                if ((line = reader.readLine()) == null) {
                    ArrayList<String> arrayList = l;
                    return arrayList;
                }
                l.add(line);
                continue;
                break;
            }
        } catch (Exception e) {
            Debug.debugException(e);
            l.clear();
            l.add(s);
            ArrayList<String> arrayList = l;
            return arrayList;
        } finally {
            try {
                reader.close();
            } catch (Exception e) {
                Debug.debugException(e);
            }
        }
    }

    @NotNull
    public static String linesToString(@Nullable CharSequence ... lines) {
        if (lines == null) {
            return "";
        }
        return StaticUtils.linesToString(Arrays.asList(lines));
    }

    @NotNull
    public static String linesToString(@Nullable List<? extends CharSequence> lines) {
        if (lines == null) {
            return "";
        }
        StringBuilder buffer = new StringBuilder();
        for (CharSequence charSequence : lines) {
            buffer.append(charSequence);
            buffer.append(EOL);
        }
        return buffer.toString();
    }

    @NotNull
    public static File constructPath(@NotNull File baseDirectory, @Nullable String ... pathElements) {
        Validator.ensureNotNull(baseDirectory);
        File f = baseDirectory;
        if (pathElements != null) {
            for (String pathElement : pathElements) {
                f = new File(f, pathElement);
            }
        }
        return f;
    }

    @NotNull
    public static byte[] byteArray(@Nullable int ... bytes) {
        if (bytes == null || bytes.length == 0) {
            return NO_BYTES;
        }
        byte[] byteArray = new byte[bytes.length];
        for (int i = 0; i < bytes.length; ++i) {
            byteArray[i] = (byte)(bytes[i] & 0xFF);
        }
        return byteArray;
    }

    public static boolean isWithinUnitTest() {
        return IS_WITHIN_UNIT_TESTS;
    }

    public static void throwErrorOrRuntimeException(@NotNull Throwable throwable) throws Error, RuntimeException {
        Validator.ensureNotNull(throwable);
        if (throwable instanceof Error) {
            throw (Error)throwable;
        }
        if (throwable instanceof RuntimeException) {
            throw (RuntimeException)throwable;
        }
        throw new RuntimeException(throwable);
    }

    public static void rethrowIfErrorOrRuntimeException(@NotNull Throwable throwable) throws Error, RuntimeException {
        if (throwable instanceof Error) {
            throw (Error)throwable;
        }
        if (throwable instanceof RuntimeException) {
            throw (RuntimeException)throwable;
        }
    }

    public static void rethrowIfError(@NotNull Throwable throwable) throws Error {
        if (throwable instanceof Error) {
            throw (Error)throwable;
        }
    }

    public static int computeMapCapacity(int expectedItemCount) {
        switch (expectedItemCount) {
            case 0: {
                return 0;
            }
            case 1: {
                return 2;
            }
            case 2: {
                return 3;
            }
            case 3: {
                return 5;
            }
            case 4: {
                return 6;
            }
            case 5: {
                return 7;
            }
            case 6: {
                return 9;
            }
            case 7: {
                return 10;
            }
            case 8: {
                return 11;
            }
            case 9: {
                return 13;
            }
            case 10: {
                return 14;
            }
            case 11: {
                return 15;
            }
            case 12: {
                return 17;
            }
            case 13: {
                return 18;
            }
            case 14: {
                return 19;
            }
            case 15: {
                return 21;
            }
            case 16: {
                return 22;
            }
            case 17: {
                return 23;
            }
            case 18: {
                return 25;
            }
            case 19: {
                return 26;
            }
            case 20: {
                return 27;
            }
            case 30: {
                return 41;
            }
            case 40: {
                return 54;
            }
            case 50: {
                return 67;
            }
            case 60: {
                return 81;
            }
            case 70: {
                return 94;
            }
            case 80: {
                return 107;
            }
            case 90: {
                return 121;
            }
            case 100: {
                return 134;
            }
            case 110: {
                return 147;
            }
            case 120: {
                return 161;
            }
            case 130: {
                return 174;
            }
            case 140: {
                return 187;
            }
            case 150: {
                return 201;
            }
            case 160: {
                return 214;
            }
            case 170: {
                return 227;
            }
            case 180: {
                return 241;
            }
            case 190: {
                return 254;
            }
            case 200: {
                return 267;
            }
        }
        Validator.ensureTrue(expectedItemCount >= 0, "StaticUtils.computeMapOrSetCapacity.expectedItemCount must be greater than or equal to zero.");
        if (expectedItemCount > 0x1FFFFFFF) {
            int computedCapacity = (int)((double)expectedItemCount / 0.75) + 1;
            if (computedCapacity <= expectedItemCount) {
                return expectedItemCount;
            }
            return computedCapacity;
        }
        return expectedItemCount * 4 / 3 + 1;
    }

    @SafeVarargs
    @NotNull
    public static <T> Set<T> setOf(@NotNull T ... items) {
        return Collections.unmodifiableSet(new LinkedHashSet<T>(Arrays.asList(items)));
    }

    @SafeVarargs
    @NotNull
    public static <T> HashSet<T> hashSetOf(@NotNull T ... items) {
        return new HashSet<T>(Arrays.asList(items));
    }

    @SafeVarargs
    @NotNull
    public static <T> LinkedHashSet<T> linkedHashSetOf(@NotNull T ... items) {
        return new LinkedHashSet<T>(Arrays.asList(items));
    }

    @SafeVarargs
    @NotNull
    public static <T> TreeSet<T> treeSetOf(@NotNull T ... items) {
        return new TreeSet<T>(Arrays.asList(items));
    }

    @NotNull
    public static <K, V> Map<K, V> mapOf(@NotNull K key, @NotNull V value) {
        return Collections.singletonMap(key, value);
    }

    @NotNull
    public static <K, V> Map<K, V> mapOf(@NotNull K key1, @NotNull V value1, @NotNull K key2, @NotNull V value2) {
        LinkedHashMap<K, V> map = new LinkedHashMap<K, V>(StaticUtils.computeMapCapacity(2));
        map.put(key1, value1);
        map.put(key2, value2);
        return Collections.unmodifiableMap(map);
    }

    @NotNull
    public static <K, V> Map<K, V> mapOf(@NotNull K key1, @NotNull V value1, @NotNull K key2, @NotNull V value2, @NotNull K key3, @NotNull V value3) {
        LinkedHashMap<K, V> map = new LinkedHashMap<K, V>(StaticUtils.computeMapCapacity(3));
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        return Collections.unmodifiableMap(map);
    }

    @NotNull
    public static <K, V> Map<K, V> mapOf(@NotNull K key1, @NotNull V value1, @NotNull K key2, @NotNull V value2, @NotNull K key3, @NotNull V value3, @NotNull K key4, @NotNull V value4) {
        LinkedHashMap<K, V> map = new LinkedHashMap<K, V>(StaticUtils.computeMapCapacity(4));
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        map.put(key4, value4);
        return Collections.unmodifiableMap(map);
    }

    @NotNull
    public static <K, V> Map<K, V> mapOf(@NotNull K key1, @NotNull V value1, @NotNull K key2, @NotNull V value2, @NotNull K key3, @NotNull V value3, @NotNull K key4, @NotNull V value4, @NotNull K key5, @NotNull V value5) {
        LinkedHashMap<K, V> map = new LinkedHashMap<K, V>(StaticUtils.computeMapCapacity(5));
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        map.put(key4, value4);
        map.put(key5, value5);
        return Collections.unmodifiableMap(map);
    }

    @NotNull
    public static <K, V> Map<K, V> mapOf(@NotNull K key1, @NotNull V value1, @NotNull K key2, @NotNull V value2, @NotNull K key3, @NotNull V value3, @NotNull K key4, @NotNull V value4, @NotNull K key5, @NotNull V value5, @NotNull K key6, @NotNull V value6) {
        LinkedHashMap<K, V> map = new LinkedHashMap<K, V>(StaticUtils.computeMapCapacity(6));
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        map.put(key4, value4);
        map.put(key5, value5);
        map.put(key6, value6);
        return Collections.unmodifiableMap(map);
    }

    @NotNull
    public static <K, V> Map<K, V> mapOf(@NotNull K key1, @NotNull V value1, @NotNull K key2, @NotNull V value2, @NotNull K key3, @NotNull V value3, @NotNull K key4, @NotNull V value4, @NotNull K key5, @NotNull V value5, @NotNull K key6, @NotNull V value6, @NotNull K key7, @NotNull V value7) {
        LinkedHashMap<K, V> map = new LinkedHashMap<K, V>(StaticUtils.computeMapCapacity(7));
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        map.put(key4, value4);
        map.put(key5, value5);
        map.put(key6, value6);
        map.put(key7, value7);
        return Collections.unmodifiableMap(map);
    }

    @NotNull
    public static <K, V> Map<K, V> mapOf(@NotNull K key1, @NotNull V value1, @NotNull K key2, @NotNull V value2, @NotNull K key3, @NotNull V value3, @NotNull K key4, @NotNull V value4, @NotNull K key5, @NotNull V value5, @NotNull K key6, @NotNull V value6, @NotNull K key7, @NotNull V value7, @NotNull K key8, @NotNull V value8) {
        LinkedHashMap<K, V> map = new LinkedHashMap<K, V>(StaticUtils.computeMapCapacity(8));
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        map.put(key4, value4);
        map.put(key5, value5);
        map.put(key6, value6);
        map.put(key7, value7);
        map.put(key8, value8);
        return Collections.unmodifiableMap(map);
    }

    @NotNull
    public static <K, V> Map<K, V> mapOf(@NotNull K key1, @NotNull V value1, @NotNull K key2, @NotNull V value2, @NotNull K key3, @NotNull V value3, @NotNull K key4, @NotNull V value4, @NotNull K key5, @NotNull V value5, @NotNull K key6, @NotNull V value6, @NotNull K key7, @NotNull V value7, @NotNull K key8, @NotNull V value8, @NotNull K key9, @NotNull V value9) {
        LinkedHashMap<K, V> map = new LinkedHashMap<K, V>(StaticUtils.computeMapCapacity(9));
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        map.put(key4, value4);
        map.put(key5, value5);
        map.put(key6, value6);
        map.put(key7, value7);
        map.put(key8, value8);
        map.put(key9, value9);
        return Collections.unmodifiableMap(map);
    }

    @NotNull
    public static <K, V> Map<K, V> mapOf(@NotNull K key1, @NotNull V value1, @NotNull K key2, @NotNull V value2, @NotNull K key3, @NotNull V value3, @NotNull K key4, @NotNull V value4, @NotNull K key5, @NotNull V value5, @NotNull K key6, @NotNull V value6, @NotNull K key7, @NotNull V value7, @NotNull K key8, @NotNull V value8, @NotNull K key9, @NotNull V value9, @NotNull K key10, @NotNull V value10) {
        LinkedHashMap<K, V> map = new LinkedHashMap<K, V>(StaticUtils.computeMapCapacity(10));
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        map.put(key4, value4);
        map.put(key5, value5);
        map.put(key6, value6);
        map.put(key7, value7);
        map.put(key8, value8);
        map.put(key9, value9);
        map.put(key10, value10);
        return Collections.unmodifiableMap(map);
    }

    @SafeVarargs
    @NotNull
    public static <T> Map<T, T> mapOf(@Nullable T ... items) {
        if (items == null || items.length == 0) {
            return Collections.emptyMap();
        }
        Validator.ensureTrue(items.length % 2 == 0, "StaticUtils.mapOf.items must have an even number of elements");
        int numEntries = items.length / 2;
        LinkedHashMap<T, T> map = new LinkedHashMap<T, T>(StaticUtils.computeMapCapacity(numEntries));
        int i = 0;
        while (i < items.length) {
            map.put(items[i++], items[i++]);
        }
        return Collections.unmodifiableMap(map);
    }

    @SafeVarargs
    @NotNull
    public static <K, V> Map<K, V> mapOfObjectPairs(@Nullable ObjectPair<K, V> ... items) {
        if (items == null || items.length == 0) {
            return Collections.emptyMap();
        }
        LinkedHashMap<K, V> map = new LinkedHashMap<K, V>(StaticUtils.computeMapCapacity(items.length));
        for (ObjectPair<K, V> item : items) {
            map.put(item.getFirst(), item.getSecond());
        }
        return Collections.unmodifiableMap(map);
    }

    @NotNull
    public static Set<InetAddress> getAllLocalAddresses(@Nullable NameResolver nameResolver) {
        return StaticUtils.getAllLocalAddresses(nameResolver, true);
    }

    @NotNull
    public static Set<InetAddress> getAllLocalAddresses(@Nullable NameResolver nameResolver, boolean includeLoopback) {
        NameResolver resolver = nameResolver == null ? LDAPConnectionOptions.DEFAULT_NAME_RESOLVER : nameResolver;
        LinkedHashSet<InetAddress> localAddresses = new LinkedHashSet<InetAddress>(StaticUtils.computeMapCapacity(10));
        try {
            InetAddress localHostAddress = resolver.getLocalHost();
            if (includeLoopback || !localHostAddress.isLoopbackAddress()) {
                localAddresses.add(localHostAddress);
            }
        } catch (Exception e) {
            Debug.debugException(e);
        }
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface networkInterface = networkInterfaces.nextElement();
                if (!includeLoopback && networkInterface.isLoopback()) continue;
                Enumeration<InetAddress> interfaceAddresses = networkInterface.getInetAddresses();
                while (interfaceAddresses.hasMoreElements()) {
                    InetAddress address = interfaceAddresses.nextElement();
                    if (!includeLoopback && address.isLoopbackAddress()) continue;
                    localAddresses.add(address);
                }
            }
        } catch (Exception e) {
            Debug.debugException(e);
        }
        if (includeLoopback) {
            try {
                localAddresses.add(resolver.getLoopbackAddress());
            } catch (Exception e) {
                Debug.debugException(e);
            }
        }
        return Collections.unmodifiableSet(localAddresses);
    }

    @Nullable
    public static String getCanonicalHostNameIfAvailable(@Nullable NameResolver nameResolver, @NotNull InetAddress address) {
        NameResolver resolver = nameResolver == null ? LDAPConnectionOptions.DEFAULT_NAME_RESOLVER : nameResolver;
        String hostAddress = address.getHostAddress();
        String trimmedHostAddress = StaticUtils.trimInterfaceNameFromHostAddress(hostAddress);
        String canonicalHostName = resolver.getCanonicalHostName(address);
        if (canonicalHostName == null || canonicalHostName.equalsIgnoreCase(hostAddress) || canonicalHostName.equalsIgnoreCase(trimmedHostAddress)) {
            return null;
        }
        return canonicalHostName;
    }

    @NotNull
    public static Set<String> getAvailableCanonicalHostNames(@Nullable NameResolver nameResolver, @NotNull Collection<InetAddress> addresses) {
        NameResolver resolver = nameResolver == null ? LDAPConnectionOptions.DEFAULT_NAME_RESOLVER : nameResolver;
        LinkedHashSet<String> canonicalHostNames = new LinkedHashSet<String>(StaticUtils.computeMapCapacity(addresses.size()));
        for (InetAddress address : addresses) {
            String canonicalHostName = StaticUtils.getCanonicalHostNameIfAvailable(resolver, address);
            if (canonicalHostName == null) continue;
            canonicalHostNames.add(canonicalHostName);
        }
        return Collections.unmodifiableSet(canonicalHostNames);
    }

    @NotNull
    public static String trimInterfaceNameFromHostAddress(@NotNull String hostAddress) {
        int percentPos = hostAddress.indexOf(37);
        if (percentPos > 0) {
            return hostAddress.substring(0, percentPos);
        }
        return hostAddress;
    }

    public static boolean isIANAReservedIPAddress(@NotNull InetAddress address, boolean includePrivateUseNetworkAddresses) {
        if (address instanceof Inet4Address) {
            return StaticUtils.isIANAReservedIPv4Address((Inet4Address)address, includePrivateUseNetworkAddresses);
        }
        if (address instanceof Inet6Address) {
            return StaticUtils.isIANAReservedIPv6Address((Inet6Address)address, includePrivateUseNetworkAddresses);
        }
        return false;
    }

    public static boolean isIANAReservedIPv4Address(@NotNull Inet4Address address, boolean includePrivateUseNetworkAddresses) {
        byte[] addressBytes = address.getAddress();
        int firstOctet = addressBytes[0] & 0xFF;
        int secondOctet = addressBytes[1] & 0xFF;
        int thirdOctet = addressBytes[2] & 0xFF;
        switch (firstOctet) {
            case 0: 
            case 127: 
            case 224: 
            case 225: 
            case 226: 
            case 227: 
            case 228: 
            case 229: 
            case 230: 
            case 231: 
            case 232: 
            case 233: 
            case 234: 
            case 235: 
            case 236: 
            case 237: 
            case 238: 
            case 239: 
            case 240: 
            case 241: 
            case 242: 
            case 243: 
            case 244: 
            case 245: 
            case 246: 
            case 247: 
            case 248: 
            case 249: 
            case 250: 
            case 251: 
            case 252: 
            case 253: 
            case 254: 
            case 255: {
                return true;
            }
            case 10: {
                return includePrivateUseNetworkAddresses;
            }
            case 100: {
                return secondOctet >= 64 && secondOctet <= 127;
            }
            case 169: {
                return secondOctet == 254;
            }
            case 172: {
                if (secondOctet >= 16 && secondOctet <= 31) {
                    return includePrivateUseNetworkAddresses;
                }
                return false;
            }
            case 192: {
                if (secondOctet == 0) {
                    return thirdOctet == 0 || thirdOctet == 2;
                }
                if (secondOctet == 88) {
                    return thirdOctet == 99;
                }
                if (secondOctet == 168) {
                    return includePrivateUseNetworkAddresses;
                }
                return false;
            }
            case 198: {
                if (secondOctet >= 18 && secondOctet <= 19) {
                    return true;
                }
                return secondOctet == 51 && thirdOctet == 100;
            }
            case 203: {
                return secondOctet == 0 && thirdOctet == 113;
            }
        }
        return false;
    }

    public static boolean isIANAReservedIPv6Address(@NotNull Inet6Address address, boolean includePrivateUseNetworkAddresses) {
        byte[] addressBytes = address.getAddress();
        int firstOctet = addressBytes[0] & 0xFF;
        if (firstOctet >= 32 && firstOctet <= 63) {
            return false;
        }
        if (firstOctet >= 252 && firstOctet <= 253) {
            return includePrivateUseNetworkAddresses;
        }
        return true;
    }

    @NotNull
    public static byte[] readFileBytes(@NotNull String path) throws IOException {
        return StaticUtils.readFileBytes(new File(path));
    }

    @NotNull
    public static byte[] readFileBytes(@NotNull File file) throws IOException {
        ByteStringBuffer buffer = new ByteStringBuffer((int)file.length());
        buffer.readFrom(file);
        return buffer.toByteArray();
    }

    @NotNull
    public static String readFileAsString(@NotNull String path, boolean includeFinalLineBreak) throws IOException {
        return StaticUtils.readFileAsString(new File(path), includeFinalLineBreak);
    }

    @NotNull
    public static String readFileAsString(@NotNull File file, boolean includeFinalLineBreak) throws IOException {
        ByteStringBuffer buffer = new ByteStringBuffer((int)file.length());
        buffer.readFrom(file);
        if (!includeFinalLineBreak) {
            if (buffer.endsWith(EOL_BYTES_CR_LF)) {
                buffer.setLength(buffer.length() - EOL_BYTES_CR_LF.length);
            } else if (buffer.endsWith(EOL_BYTES_LF)) {
                buffer.setLength(buffer.length() - EOL_BYTES_LF.length);
            }
        }
        return buffer.toString();
    }

    @NotNull
    public static List<String> readFileLines(@NotNull String path) throws IOException {
        return StaticUtils.readFileLines(new File(path));
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @NotNull
    public static List<String> readFileLines(@NotNull File file) throws IOException {
        fileReader = new FileReader(file);
        var2_2 = null;
        try {
            bufferedReader = new BufferedReader(fileReader);
            var4_5 = null;
            lines = new ArrayList<String>();
lbl8:
            // 2 sources

            while (true) {
                line = bufferedReader.readLine();
                if (line != null) ** GOTO lbl38
                var7_9 = Collections.unmodifiableList(lines);
                if (bufferedReader == null) return var7_9;
                if (var4_5 != null) {
                }
                ** GOTO lbl36
                break;
            }
            {
                catch (Throwable var5_7) {
                    var4_5 = var5_7;
                    throw var5_7;
                }
                catch (Throwable var9_12) {
                    if (bufferedReader == null) throw var9_12;
                    if (var4_5 == null) {
                        bufferedReader.close();
                        throw var9_12;
                    }
                    try {
                        bufferedReader.close();
                        throw var9_12;
                    } catch (Throwable x2) {
                        var4_5.addSuppressed(x2);
                        throw var9_12;
                    }
                }
                try {
                    bufferedReader.close();
                    return var7_9;
                } catch (Throwable x2) {
                    var4_5.addSuppressed(x2);
                    return var7_9;
                }
lbl36:
                // 1 sources

                bufferedReader.close();
                return var7_9;
lbl38:
                // 1 sources

                ** try [egrp 5[TRYBLOCK] [8 : 115->174)] { 
lbl-1000:
                // 1 sources

                {
                    lines.add(line);
                    ** continue;
                }
            }
        } lbl42:
        // 2 sources

        catch (Throwable var3_4) {
            var2_2 = var3_4;
            throw var3_4;
        } finally {
            if (fileReader != null) {
                if (var2_2 != null) {
                    try {
                        fileReader.close();
                    } catch (Throwable x2) {
                        var2_2.addSuppressed(x2);
                    }
                } else {
                    fileReader.close();
                }
            }
        }
    }

    public static void writeFile(@NotNull String path, @NotNull byte[] bytes) throws IOException {
        StaticUtils.writeFile(new File(path), bytes);
    }

    public static void writeFile(@NotNull File file, @NotNull byte[] bytes) throws IOException {
        try (FileOutputStream outputStream2 = new FileOutputStream(file);){
            outputStream2.write(bytes);
        }
    }

    public static void writeFile(@NotNull String path, @NotNull CharSequence ... lines) throws IOException {
        StaticUtils.writeFile(new File(path), lines);
    }

    public static void writeFile(@NotNull File file, @NotNull CharSequence ... lines) throws IOException {
        StaticUtils.writeFile(file, StaticUtils.toList(lines));
    }

    public static void writeFile(@NotNull String path, @Nullable List<? extends CharSequence> lines) throws IOException {
        StaticUtils.writeFile(new File(path), lines);
    }

    public static void writeFile(@NotNull File file, @Nullable List<? extends CharSequence> lines) throws IOException {
        try (PrintWriter writer = new PrintWriter(file);){
            if (lines != null) {
                for (CharSequence charSequence : lines) {
                    writer.println(charSequence);
                }
            }
        }
    }

    @NotNull
    public static byte[] randomBytes(int numBytes, boolean secure) {
        byte[] byteArray = new byte[numBytes];
        StaticUtils.getThreadLocalRandom(secure).nextBytes(byteArray);
        return byteArray;
    }

    public static int randomInt(int lowerBound, int upperBound, boolean secure) {
        long span = 1L + (long)upperBound - (long)lowerBound;
        long randomLong = StaticUtils.getThreadLocalRandom(secure).nextLong();
        long positiveLong = randomLong & Long.MAX_VALUE;
        long valueWithinSpan = positiveLong % span;
        return (int)((long)lowerBound + valueWithinSpan);
    }

    @NotNull
    public static String randomAlphabeticString(int length, boolean secure) {
        return StaticUtils.randomString(length, LOWERCASE_LETTERS, secure);
    }

    @NotNull
    public static String randomNumericString(int length, boolean secure) {
        return StaticUtils.randomString(length, NUMERIC_DIGITS, secure);
    }

    @NotNull
    public static String randomAlphanumericString(int length, boolean secure) {
        return StaticUtils.randomString(length, ALPHANUMERIC_CHARACTERS, secure);
    }

    @NotNull
    public static String randomString(int length, @NotNull char[] allowedChars, boolean secure) {
        StringBuilder buffer = new StringBuilder(length);
        Random random = StaticUtils.getThreadLocalRandom(secure);
        for (int i = 0; i < length; ++i) {
            buffer.append(allowedChars[random.nextInt(allowedChars.length)]);
        }
        return buffer.toString();
    }

    @NotNull
    private static Random getThreadLocalRandom(boolean secure) {
        if (secure) {
            return ThreadLocalSecureRandom.get();
        }
        return ThreadLocalRandom.get();
    }

    static {
        int terminalWidth = 80;
        String columnsEnvVar = StaticUtils.getEnvironmentVariable("COLUMNS");
        if (columnsEnvVar != null) {
            try {
                terminalWidth = Integer.parseInt(columnsEnvVar);
            } catch (Exception e) {
                Debug.debugException(e);
            }
        }
        TERMINAL_WIDTH_COLUMNS = terminalWidth;
        LOWERCASE_LETTERS = "abcdefghijklmnopqrstuvwxyz".toCharArray();
        NUMERIC_DIGITS = "0123456789".toCharArray();
        ALPHANUMERIC_CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();
    }
}

