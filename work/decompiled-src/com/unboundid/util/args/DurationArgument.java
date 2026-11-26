/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.args;

import com.unboundid.util.Debug;
import com.unboundid.util.LDAPSDKUsageException;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.args.ArgsMessages;
import com.unboundid.util.args.Argument;
import com.unboundid.util.args.ArgumentException;
import com.unboundid.util.args.ArgumentValueValidator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class DurationArgument
extends Argument {
    private static final long serialVersionUID = -8824262632728709264L;
    @NotNull
    private final List<ArgumentValueValidator> validators;
    @Nullable
    private final Long defaultValueNanos;
    private final long maxValueNanos;
    private final long minValueNanos;
    @Nullable
    private Long valueNanos;
    @NotNull
    private final String lowerBoundStr;
    @NotNull
    private final String upperBoundStr;

    public DurationArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, @NotNull String description) throws ArgumentException {
        this(shortIdentifier, longIdentifier, false, null, description);
    }

    public DurationArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, boolean isRequired, @Nullable String valuePlaceholder, @NotNull String description) throws ArgumentException {
        this(shortIdentifier, longIdentifier, isRequired, valuePlaceholder, description, null, null, null, null, null, null);
    }

    public DurationArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, boolean isRequired, @Nullable String valuePlaceholder, @NotNull String description, @Nullable Long defaultValue, @Nullable TimeUnit defaultValueUnit, @Nullable Long lowerBound, @Nullable TimeUnit lowerBoundUnit, @Nullable Long upperBound, @Nullable TimeUnit upperBoundUnit) throws ArgumentException {
        super(shortIdentifier, longIdentifier, isRequired, 1, valuePlaceholder == null ? ArgsMessages.INFO_PLACEHOLDER_DURATION.get() : valuePlaceholder, description);
        if (defaultValue == null) {
            this.defaultValueNanos = null;
        } else {
            if (defaultValueUnit == null) {
                throw new ArgumentException(ArgsMessages.ERR_DURATION_DEFAULT_REQUIRES_UNIT.get(this.getIdentifierString()));
            }
            this.defaultValueNanos = defaultValueUnit.toNanos(defaultValue);
        }
        if (lowerBound == null) {
            this.minValueNanos = 0L;
            this.lowerBoundStr = "0ns";
        } else {
            if (lowerBoundUnit == null) {
                throw new ArgumentException(ArgsMessages.ERR_DURATION_LOWER_REQUIRES_UNIT.get(this.getIdentifierString()));
            }
            this.minValueNanos = lowerBoundUnit.toNanos(lowerBound);
            switch (lowerBoundUnit) {
                case NANOSECONDS: {
                    this.lowerBoundStr = this.minValueNanos + "ns";
                    break;
                }
                case MICROSECONDS: {
                    this.lowerBoundStr = lowerBound + "us";
                    break;
                }
                case MILLISECONDS: {
                    this.lowerBoundStr = lowerBound + "ms";
                    break;
                }
                case SECONDS: {
                    this.lowerBoundStr = lowerBound + "s";
                    break;
                }
                case MINUTES: {
                    this.lowerBoundStr = lowerBound + "m";
                    break;
                }
                case HOURS: {
                    this.lowerBoundStr = lowerBound + "h";
                    break;
                }
                case DAYS: {
                    this.lowerBoundStr = lowerBound + "d";
                    break;
                }
                default: {
                    throw new LDAPSDKUsageException(ArgsMessages.ERR_DURATION_UNSUPPORTED_LOWER_BOUND_UNIT.get(lowerBoundUnit.name()));
                }
            }
        }
        if (upperBound == null) {
            this.maxValueNanos = Long.MAX_VALUE;
            this.upperBoundStr = "9223372036854775807ns";
        } else {
            if (upperBoundUnit == null) {
                throw new ArgumentException(ArgsMessages.ERR_DURATION_UPPER_REQUIRES_UNIT.get(this.getIdentifierString()));
            }
            this.maxValueNanos = upperBoundUnit.toNanos(upperBound);
            switch (upperBoundUnit) {
                case NANOSECONDS: {
                    this.upperBoundStr = this.minValueNanos + "ns";
                    break;
                }
                case MICROSECONDS: {
                    this.upperBoundStr = upperBound + "us";
                    break;
                }
                case MILLISECONDS: {
                    this.upperBoundStr = upperBound + "ms";
                    break;
                }
                case SECONDS: {
                    this.upperBoundStr = upperBound + "s";
                    break;
                }
                case MINUTES: {
                    this.upperBoundStr = upperBound + "m";
                    break;
                }
                case HOURS: {
                    this.upperBoundStr = upperBound + "h";
                    break;
                }
                case DAYS: {
                    this.upperBoundStr = upperBound + "d";
                    break;
                }
                default: {
                    throw new LDAPSDKUsageException(ArgsMessages.ERR_DURATION_UNSUPPORTED_UPPER_BOUND_UNIT.get(upperBoundUnit.name()));
                }
            }
        }
        if (this.minValueNanos > this.maxValueNanos) {
            throw new ArgumentException(ArgsMessages.ERR_DURATION_LOWER_GT_UPPER.get(this.getIdentifierString(), this.lowerBoundStr, this.upperBoundStr));
        }
        this.valueNanos = null;
        this.validators = new ArrayList<ArgumentValueValidator>(5);
    }

    private DurationArgument(@NotNull DurationArgument source2) {
        super(source2);
        this.defaultValueNanos = source2.defaultValueNanos;
        this.maxValueNanos = source2.maxValueNanos;
        this.minValueNanos = source2.minValueNanos;
        this.lowerBoundStr = source2.lowerBoundStr;
        this.upperBoundStr = source2.upperBoundStr;
        this.validators = new ArrayList<ArgumentValueValidator>(source2.validators);
        this.valueNanos = null;
    }

    public long getLowerBound(@NotNull TimeUnit unit) {
        return unit.convert(this.minValueNanos, TimeUnit.NANOSECONDS);
    }

    public long getUpperBound(@NotNull TimeUnit unit) {
        return unit.convert(this.maxValueNanos, TimeUnit.NANOSECONDS);
    }

    @Override
    @NotNull
    public List<String> getValueStringRepresentations(boolean useDefault) {
        long v;
        if (this.valueNanos != null) {
            v = this.valueNanos;
        } else if (useDefault && this.defaultValueNanos != null) {
            v = this.defaultValueNanos;
        } else {
            return Collections.emptyList();
        }
        return Collections.singletonList(DurationArgument.nanosToDuration(v));
    }

    @Override
    protected boolean hasDefaultValue() {
        return this.defaultValueNanos != null;
    }

    @Nullable
    public Long getDefaultValue(@NotNull TimeUnit unit) {
        if (this.defaultValueNanos == null) {
            return null;
        }
        return unit.convert(this.defaultValueNanos, TimeUnit.NANOSECONDS);
    }

    @Nullable
    public Long getValue(@NotNull TimeUnit unit) {
        if (this.valueNanos == null) {
            if (this.defaultValueNanos == null) {
                return null;
            }
            return unit.convert(this.defaultValueNanos, TimeUnit.NANOSECONDS);
        }
        return unit.convert(this.valueNanos, TimeUnit.NANOSECONDS);
    }

    public void addValueValidator(@NotNull ArgumentValueValidator validator) {
        this.validators.add(validator);
    }

    @Override
    protected void addValue(@NotNull String valueString) throws ArgumentException {
        long proposedValueNanos;
        if (this.valueNanos != null) {
            throw new ArgumentException(ArgsMessages.ERR_ARG_MAX_OCCURRENCES_EXCEEDED.get(this.getIdentifierString()));
        }
        try {
            proposedValueNanos = DurationArgument.parseDuration(valueString, TimeUnit.NANOSECONDS);
        } catch (ArgumentException ae) {
            Debug.debugException(ae);
            throw new ArgumentException(ArgsMessages.ERR_DURATION_MALFORMED_VALUE.get(valueString, this.getIdentifierString(), ae.getMessage()), ae);
        }
        if (proposedValueNanos < this.minValueNanos) {
            throw new ArgumentException(ArgsMessages.ERR_DURATION_BELOW_LOWER_BOUND.get(this.getIdentifierString(), this.lowerBoundStr));
        }
        if (proposedValueNanos > this.maxValueNanos) {
            throw new ArgumentException(ArgsMessages.ERR_DURATION_ABOVE_UPPER_BOUND.get(this.getIdentifierString(), this.upperBoundStr));
        }
        for (ArgumentValueValidator v : this.validators) {
            v.validateArgumentValue(this, valueString);
        }
        this.valueNanos = proposedValueNanos;
    }

    public static long parseDuration(@NotNull String durationString, @NotNull TimeUnit timeUnit) throws ArgumentException {
        TimeUnit unitFromString;
        String lowerStr = StaticUtils.toLowerCase(durationString);
        if (lowerStr.isEmpty()) {
            throw new ArgumentException(ArgsMessages.ERR_DURATION_EMPTY_VALUE.get());
        }
        boolean digitFound = false;
        boolean nonDigitFound = false;
        int nonDigitPos = -1;
        for (int i = 0; i < lowerStr.length(); ++i) {
            char c = lowerStr.charAt(i);
            if (!Character.isDigit(c)) {
                nonDigitFound = true;
                nonDigitPos = i;
                if (digitFound) break;
                throw new ArgumentException(ArgsMessages.ERR_DURATION_NO_DIGIT.get());
            }
            digitFound = true;
        }
        if (!nonDigitFound) {
            throw new ArgumentException(ArgsMessages.ERR_DURATION_NO_UNIT.get());
        }
        long integerPortion = Long.parseLong(lowerStr.substring(0, nonDigitPos));
        String unitStr = lowerStr.substring(nonDigitPos).trim();
        if (unitStr.equals("ns") || unitStr.equals("nano") || unitStr.equals("nanos") || unitStr.equals("nanosecond") || unitStr.equals("nanoseconds")) {
            unitFromString = TimeUnit.NANOSECONDS;
        } else if (unitStr.equals("us") || unitStr.equals("micro") || unitStr.equals("micros") || unitStr.equals("microsecond") || unitStr.equals("microseconds")) {
            unitFromString = TimeUnit.MICROSECONDS;
        } else if (unitStr.equals("ms") || unitStr.equals("milli") || unitStr.equals("millis") || unitStr.equals("millisecond") || unitStr.equals("milliseconds")) {
            unitFromString = TimeUnit.MILLISECONDS;
        } else if (unitStr.equals("s") || unitStr.equals("sec") || unitStr.equals("secs") || unitStr.equals("second") || unitStr.equals("seconds")) {
            unitFromString = TimeUnit.SECONDS;
        } else if (unitStr.equals("m") || unitStr.equals("min") || unitStr.equals("mins") || unitStr.equals("minute") || unitStr.equals("minutes")) {
            integerPortion *= 60L;
            unitFromString = TimeUnit.SECONDS;
        } else if (unitStr.equals("h") || unitStr.equals("hr") || unitStr.equals("hrs") || unitStr.equals("hour") || unitStr.equals("hours")) {
            integerPortion *= 3600L;
            unitFromString = TimeUnit.SECONDS;
        } else if (unitStr.equals("d") || unitStr.equals("day") || unitStr.equals("days")) {
            integerPortion *= 86400L;
            unitFromString = TimeUnit.SECONDS;
        } else if (unitStr.equals("w") || unitStr.equals("week") || unitStr.equals("weeks")) {
            integerPortion *= 604800L;
            unitFromString = TimeUnit.SECONDS;
        } else {
            throw new ArgumentException(ArgsMessages.ERR_DURATION_UNRECOGNIZED_UNIT.get(unitStr));
        }
        return timeUnit.convert(integerPortion, unitFromString);
    }

    @Override
    @NotNull
    public String getDataTypeName() {
        return ArgsMessages.INFO_DURATION_TYPE_NAME.get();
    }

    @Override
    @NotNull
    public String getValueConstraints() {
        StringBuilder buffer = new StringBuilder();
        buffer.append(ArgsMessages.INFO_DURATION_CONSTRAINTS_FORMAT.get());
        buffer.append("  ");
        buffer.append(ArgsMessages.INFO_DURATION_CONSTRAINTS_LOWER_AND_UPPER_BOUND.get(this.lowerBoundStr, this.upperBoundStr));
        return buffer.toString();
    }

    @Override
    protected void reset() {
        super.reset();
        this.valueNanos = null;
    }

    @Override
    @NotNull
    public DurationArgument getCleanCopy() {
        return new DurationArgument(this);
    }

    @NotNull
    public static String nanosToDuration(long nanos) {
        if (nanos == 0L) {
            return "0 nanoseconds";
        }
        if (nanos == 604800000000000L) {
            return "1 week";
        }
        if (nanos % 604800000000000L == 0L) {
            return nanos / 604800000000000L + " weeks";
        }
        if (nanos == 86400000000000L) {
            return "1 day";
        }
        if (nanos % 86400000000000L == 0L) {
            return nanos / 86400000000000L + " days";
        }
        if (nanos == 3600000000000L) {
            return "1 hour";
        }
        if (nanos % 3600000000000L == 0L) {
            return nanos / 3600000000000L + " hours";
        }
        if (nanos == 60000000000L) {
            return "1 minute";
        }
        if (nanos % 60000000000L == 0L) {
            return nanos / 60000000000L + " minutes";
        }
        if (nanos == 1000000000L) {
            return "1 second";
        }
        if (nanos % 1000000000L == 0L) {
            return nanos / 1000000000L + " seconds";
        }
        if (nanos == 1000000L) {
            return "1 millisecond";
        }
        if (nanos % 1000000L == 0L) {
            return nanos / 1000000L + " milliseconds";
        }
        if (nanos == 1000L) {
            return "1 microsecond";
        }
        if (nanos % 1000L == 0L) {
            return nanos / 1000L + " microseconds";
        }
        if (nanos == 1L) {
            return "1 nanosecond";
        }
        return nanos + " nanoseconds";
    }

    @Override
    protected void addToCommandLine(@NotNull List<String> argStrings) {
        if (this.valueNanos != null) {
            argStrings.add(this.getIdentifierString());
            if (this.isSensitive()) {
                argStrings.add("***REDACTED***");
            } else {
                argStrings.add(DurationArgument.nanosToDuration(this.valueNanos));
            }
        }
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("DurationArgument(");
        this.appendBasicToStringInfo(buffer);
        buffer.append(", lowerBound='");
        buffer.append(this.lowerBoundStr);
        buffer.append('\'');
        buffer.append(", upperBound='");
        buffer.append(this.upperBoundStr);
        buffer.append('\'');
        if (this.defaultValueNanos != null) {
            buffer.append(", defaultValueNanos=");
            buffer.append(this.defaultValueNanos);
        }
        buffer.append(')');
    }
}

