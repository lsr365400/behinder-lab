/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.asn1;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1Exception;
import com.unboundid.asn1.ASN1Messages;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ASN1GeneralizedTime
extends ASN1Element {
    @NotNull
    private static final ThreadLocal<SimpleDateFormat> DATE_FORMATTERS_WITHOUT_MILLIS = new ThreadLocal();
    private static final long serialVersionUID = -7215431927354583052L;
    private final long time;
    @NotNull
    private final String stringRepresentation;

    public ASN1GeneralizedTime() {
        this(24);
    }

    public ASN1GeneralizedTime(byte type) {
        this(type, System.currentTimeMillis());
    }

    public ASN1GeneralizedTime(@NotNull Date date) {
        this(24, date);
    }

    public ASN1GeneralizedTime(byte type, @NotNull Date date) {
        this(type, date.getTime());
    }

    public ASN1GeneralizedTime(long time) {
        this(24, time);
    }

    public ASN1GeneralizedTime(byte type, long time) {
        this(type, time, ASN1GeneralizedTime.encodeTimestamp(time, true));
    }

    public ASN1GeneralizedTime(@NotNull String timestamp) throws ASN1Exception {
        this(24, timestamp);
    }

    public ASN1GeneralizedTime(byte type, @NotNull String timestamp) throws ASN1Exception {
        this(type, ASN1GeneralizedTime.decodeTimestamp(timestamp), timestamp);
    }

    private ASN1GeneralizedTime(byte type, long time, @NotNull String stringRepresentation) {
        super(type, StaticUtils.getBytes(stringRepresentation));
        this.time = time;
        this.stringRepresentation = stringRepresentation;
    }

    @NotNull
    public static String encodeTimestamp(@NotNull Date date, boolean includeMilliseconds) {
        if (includeMilliseconds) {
            char c;
            String timestamp = StaticUtils.encodeGeneralizedTime(date);
            if (!timestamp.endsWith("0Z")) {
                return timestamp;
            }
            StringBuilder buffer = new StringBuilder(timestamp);
            do {
                if ((c = buffer.charAt(buffer.length() - 2)) != '0' && c != '.') continue;
                buffer.deleteCharAt(buffer.length() - 2);
            } while (c == '0');
            return buffer.toString();
        }
        SimpleDateFormat dateFormat = DATE_FORMATTERS_WITHOUT_MILLIS.get();
        if (dateFormat == null) {
            dateFormat = new SimpleDateFormat("yyyyMMddHHmmss'Z'");
            dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            DATE_FORMATTERS_WITHOUT_MILLIS.set(dateFormat);
        }
        return dateFormat.format(date);
    }

    @NotNull
    public static String encodeTimestamp(long time, boolean includeMilliseconds) {
        return ASN1GeneralizedTime.encodeTimestamp(new Date(time), includeMilliseconds);
    }

    public static long decodeTimestamp(@NotNull String timestamp) throws ASN1Exception {
        if (timestamp.length() < 15) {
            throw new ASN1Exception(ASN1Messages.ERR_GENERALIZED_TIME_STRING_TOO_SHORT.get());
        }
        if (!timestamp.endsWith("Z") && !timestamp.endsWith("z")) {
            throw new ASN1Exception(ASN1Messages.ERR_GENERALIZED_TIME_STRING_DOES_NOT_END_WITH_Z.get());
        }
        boolean hasSubSecond = false;
        for (int i = 0; i < timestamp.length() - 1; ++i) {
            char c = timestamp.charAt(i);
            if (i == 14) {
                if (c != '.') {
                    throw new ASN1Exception(ASN1Messages.ERR_GENERALIZED_TIME_STRING_CHAR_NOT_PERIOD.get(i + 1));
                }
                hasSubSecond = true;
                continue;
            }
            if (c >= '0' && c <= '9') continue;
            throw new ASN1Exception(ASN1Messages.ERR_GENERALIZED_TIME_STRING_CHAR_NOT_DIGIT.get(i + 1));
        }
        GregorianCalendar calendar = new GregorianCalendar(StaticUtils.getUTCTimeZone());
        int year = Integer.parseInt(timestamp.substring(0, 4));
        calendar.set(1, year);
        int month = Integer.parseInt(timestamp.substring(4, 6));
        if (month < 1 || month > 12) {
            throw new ASN1Exception(ASN1Messages.ERR_GENERALIZED_TIME_STRING_INVALID_MONTH.get());
        }
        calendar.set(2, month - 1);
        int day = Integer.parseInt(timestamp.substring(6, 8));
        if (day < 1 || day > 31) {
            throw new ASN1Exception(ASN1Messages.ERR_GENERALIZED_TIME_STRING_INVALID_DAY.get());
        }
        calendar.set(5, day);
        int hour = Integer.parseInt(timestamp.substring(8, 10));
        if (hour > 23) {
            throw new ASN1Exception(ASN1Messages.ERR_GENERALIZED_TIME_STRING_INVALID_HOUR.get());
        }
        calendar.set(11, hour);
        int minute = Integer.parseInt(timestamp.substring(10, 12));
        if (minute > 59) {
            throw new ASN1Exception(ASN1Messages.ERR_GENERALIZED_TIME_STRING_INVALID_MINUTE.get());
        }
        calendar.set(12, minute);
        int second = Integer.parseInt(timestamp.substring(12, 14));
        if (second > 60) {
            throw new ASN1Exception(ASN1Messages.ERR_GENERALIZED_TIME_STRING_INVALID_SECOND.get());
        }
        calendar.set(13, second);
        if (hasSubSecond) {
            boolean addOne;
            StringBuilder subSecondString = new StringBuilder(timestamp.substring(15, timestamp.length() - 1));
            while (subSecondString.length() < 3) {
                subSecondString.append('0');
            }
            if (subSecondString.length() > 3) {
                char charFour = subSecondString.charAt(3);
                addOne = charFour >= '5' && charFour <= '9';
                subSecondString.setLength(3);
            } else {
                addOne = false;
            }
            while (subSecondString.charAt(0) == '0') {
                subSecondString.deleteCharAt(0);
            }
            int millisecond = Integer.parseInt(subSecondString.toString());
            if (addOne) {
                calendar.set(14, millisecond + 1);
            } else {
                calendar.set(14, millisecond);
            }
        } else {
            calendar.set(14, 0);
        }
        return calendar.getTimeInMillis();
    }

    public long getTime() {
        return this.time;
    }

    @NotNull
    public Date getDate() {
        return new Date(this.time);
    }

    @NotNull
    public String getStringRepresentation() {
        return this.stringRepresentation;
    }

    @NotNull
    public static ASN1GeneralizedTime decodeAsGeneralizedTime(@NotNull byte[] elementBytes) throws ASN1Exception {
        try {
            int valueStartPos = 2;
            int length = elementBytes[1] & 0x7F;
            if (length != elementBytes[1]) {
                int numLengthBytes = length;
                length = 0;
                for (int i = 0; i < numLengthBytes; ++i) {
                    length <<= 8;
                    length |= elementBytes[valueStartPos++] & 0xFF;
                }
            }
            if (elementBytes.length - valueStartPos != length) {
                throw new ASN1Exception(ASN1Messages.ERR_ELEMENT_LENGTH_MISMATCH.get(length, elementBytes.length - valueStartPos));
            }
            byte[] elementValue = new byte[length];
            System.arraycopy(elementBytes, valueStartPos, elementValue, 0, length);
            return new ASN1GeneralizedTime(elementBytes[0], StaticUtils.toUTF8String(elementValue));
        } catch (ASN1Exception ae) {
            Debug.debugException(ae);
            throw ae;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new ASN1Exception(ASN1Messages.ERR_ELEMENT_DECODE_EXCEPTION.get(e), e);
        }
    }

    @NotNull
    public static ASN1GeneralizedTime decodeAsGeneralizedTime(@NotNull ASN1Element element) throws ASN1Exception {
        return new ASN1GeneralizedTime(element.getType(), StaticUtils.toUTF8String(element.getValue()));
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append(this.stringRepresentation);
    }
}

