/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.args;

import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.args.ArgsMessages;
import com.unboundid.util.args.Argument;
import com.unboundid.util.args.ArgumentException;
import com.unboundid.util.args.ArgumentValueValidator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class IntegerArgument
extends Argument {
    private static final long serialVersionUID = 3364985217337213643L;
    @NotNull
    private final ArrayList<Integer> values;
    private final int lowerBound;
    private final int upperBound;
    @NotNull
    private final List<ArgumentValueValidator> validators;
    @Nullable
    private final List<Integer> defaultValues;

    public IntegerArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, @NotNull String description) throws ArgumentException {
        this(shortIdentifier, longIdentifier, false, 1, null, description);
    }

    public IntegerArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, boolean isRequired, int maxOccurrences, @Nullable String valuePlaceholder, @NotNull String description) throws ArgumentException {
        this(shortIdentifier, longIdentifier, isRequired, maxOccurrences, valuePlaceholder, description, Integer.MIN_VALUE, Integer.MAX_VALUE, (List<Integer>)null);
    }

    public IntegerArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, boolean isRequired, int maxOccurrences, @Nullable String valuePlaceholder, @NotNull String description, int lowerBound, int upperBound) throws ArgumentException {
        this(shortIdentifier, longIdentifier, isRequired, maxOccurrences, valuePlaceholder, description, lowerBound, upperBound, (List<Integer>)null);
    }

    public IntegerArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, boolean isRequired, int maxOccurrences, @Nullable String valuePlaceholder, @NotNull String description, @Nullable Integer defaultValue) throws ArgumentException {
        this(shortIdentifier, longIdentifier, isRequired, maxOccurrences, valuePlaceholder, description, Integer.MIN_VALUE, Integer.MAX_VALUE, defaultValue == null ? null : Collections.singletonList(defaultValue));
    }

    public IntegerArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, boolean isRequired, int maxOccurrences, @Nullable String valuePlaceholder, @NotNull String description, @Nullable List<Integer> defaultValues) throws ArgumentException {
        this(shortIdentifier, longIdentifier, isRequired, maxOccurrences, valuePlaceholder, description, Integer.MIN_VALUE, Integer.MAX_VALUE, defaultValues);
    }

    public IntegerArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, boolean isRequired, int maxOccurrences, @Nullable String valuePlaceholder, @NotNull String description, int lowerBound, int upperBound, @Nullable Integer defaultValue) throws ArgumentException {
        this(shortIdentifier, longIdentifier, isRequired, maxOccurrences, valuePlaceholder, description, lowerBound, upperBound, defaultValue == null ? null : Collections.singletonList(defaultValue));
    }

    public IntegerArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, boolean isRequired, int maxOccurrences, @Nullable String valuePlaceholder, @NotNull String description, int lowerBound, int upperBound, @Nullable List<Integer> defaultValues) throws ArgumentException {
        super(shortIdentifier, longIdentifier, isRequired, maxOccurrences, valuePlaceholder == null ? ArgsMessages.INFO_PLACEHOLDER_VALUE.get() : valuePlaceholder, description);
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.defaultValues = defaultValues == null || defaultValues.isEmpty() ? null : Collections.unmodifiableList(defaultValues);
        this.values = new ArrayList(5);
        this.validators = new ArrayList<ArgumentValueValidator>(5);
    }

    private IntegerArgument(@NotNull IntegerArgument source2) {
        super(source2);
        this.lowerBound = source2.lowerBound;
        this.upperBound = source2.upperBound;
        this.defaultValues = source2.defaultValues;
        this.validators = new ArrayList<ArgumentValueValidator>(source2.validators);
        this.values = new ArrayList(5);
    }

    public int getLowerBound() {
        return this.lowerBound;
    }

    public int getUpperBound() {
        return this.upperBound;
    }

    @Nullable
    public List<Integer> getDefaultValues() {
        return this.defaultValues;
    }

    public void addValueValidator(@NotNull ArgumentValueValidator validator) {
        this.validators.add(validator);
    }

    @Override
    protected void addValue(@NotNull String valueString) throws ArgumentException {
        int intValue;
        try {
            intValue = Integer.parseInt(valueString);
        } catch (Exception e) {
            throw new ArgumentException(ArgsMessages.ERR_INTEGER_VALUE_NOT_INT.get(valueString, this.getIdentifierString()), e);
        }
        if (intValue < this.lowerBound) {
            throw new ArgumentException(ArgsMessages.ERR_INTEGER_VALUE_BELOW_LOWER_BOUND.get(intValue, this.getIdentifierString(), this.lowerBound));
        }
        if (intValue > this.upperBound) {
            throw new ArgumentException(ArgsMessages.ERR_INTEGER_VALUE_ABOVE_UPPER_BOUND.get(intValue, this.getIdentifierString(), this.upperBound));
        }
        if (this.values.size() >= this.getMaxOccurrences()) {
            throw new ArgumentException(ArgsMessages.ERR_ARG_MAX_OCCURRENCES_EXCEEDED.get(this.getIdentifierString()));
        }
        for (ArgumentValueValidator v : this.validators) {
            v.validateArgumentValue(this, valueString);
        }
        this.values.add(intValue);
    }

    @Nullable
    public Integer getValue() {
        if (this.values.isEmpty()) {
            if (this.defaultValues == null || this.defaultValues.isEmpty()) {
                return null;
            }
            return this.defaultValues.get(0);
        }
        return this.values.get(0);
    }

    @NotNull
    public List<Integer> getValues() {
        if (this.values.isEmpty() && this.defaultValues != null) {
            return this.defaultValues;
        }
        return Collections.unmodifiableList(this.values);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    @NotNull
    public List<String> getValueStringRepresentations(boolean useDefault) {
        List<Integer> intValues;
        if (this.values.isEmpty()) {
            if (!useDefault) return Collections.emptyList();
            intValues = this.defaultValues;
        } else {
            intValues = this.values;
        }
        if (intValues == null || intValues.isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<String> valueStrings = new ArrayList<String>(intValues.size());
        for (Integer i : intValues) {
            valueStrings.add(i.toString());
        }
        return Collections.unmodifiableList(valueStrings);
    }

    @Override
    protected boolean hasDefaultValue() {
        return this.defaultValues != null && !this.defaultValues.isEmpty();
    }

    @Override
    @NotNull
    public String getDataTypeName() {
        return ArgsMessages.INFO_INTEGER_TYPE_NAME.get();
    }

    @Override
    @NotNull
    public String getValueConstraints() {
        return ArgsMessages.INFO_INTEGER_CONSTRAINTS_LOWER_AND_UPPER_BOUND.get(this.lowerBound, this.upperBound);
    }

    @Override
    protected void reset() {
        super.reset();
        this.values.clear();
    }

    @Override
    @NotNull
    public IntegerArgument getCleanCopy() {
        return new IntegerArgument(this);
    }

    @Override
    protected void addToCommandLine(@NotNull List<String> argStrings) {
        for (Integer i : this.values) {
            argStrings.add(this.getIdentifierString());
            if (this.isSensitive()) {
                argStrings.add("***REDACTED");
                continue;
            }
            argStrings.add(i.toString());
        }
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("IntegerArgument(");
        this.appendBasicToStringInfo(buffer);
        buffer.append(", lowerBound=");
        buffer.append(this.lowerBound);
        buffer.append(", upperBound=");
        buffer.append(this.upperBound);
        if (this.defaultValues != null && !this.defaultValues.isEmpty()) {
            if (this.defaultValues.size() == 1) {
                buffer.append(", defaultValue='");
                buffer.append(this.defaultValues.get(0).toString());
            } else {
                buffer.append(", defaultValues={");
                Iterator<Integer> iterator2 = this.defaultValues.iterator();
                while (iterator2.hasNext()) {
                    buffer.append('\'');
                    buffer.append(iterator2.next().toString());
                    buffer.append('\'');
                    if (!iterator2.hasNext()) continue;
                    buffer.append(", ");
                }
                buffer.append('}');
            }
        }
        buffer.append(')');
    }
}

