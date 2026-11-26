/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.args;

import com.unboundid.ldap.sdk.DN;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.util.Debug;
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
public final class DNArgument
extends Argument {
    private static final long serialVersionUID = 7956577383262400167L;
    @NotNull
    private final ArrayList<DN> values;
    @NotNull
    private final List<ArgumentValueValidator> validators;
    @Nullable
    private final List<DN> defaultValues;

    public DNArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, @NotNull String description) throws ArgumentException {
        this(shortIdentifier, longIdentifier, false, 1, null, description);
    }

    public DNArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, boolean isRequired, int maxOccurrences, @Nullable String valuePlaceholder, @NotNull String description) throws ArgumentException {
        this(shortIdentifier, longIdentifier, isRequired, maxOccurrences, valuePlaceholder, description, (List<DN>)null);
    }

    public DNArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, boolean isRequired, int maxOccurrences, @Nullable String valuePlaceholder, @NotNull String description, @Nullable DN defaultValue) throws ArgumentException {
        this(shortIdentifier, longIdentifier, isRequired, maxOccurrences, valuePlaceholder, description, defaultValue == null ? null : Collections.singletonList(defaultValue));
    }

    public DNArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, boolean isRequired, int maxOccurrences, @Nullable String valuePlaceholder, @NotNull String description, @Nullable List<DN> defaultValues) throws ArgumentException {
        super(shortIdentifier, longIdentifier, isRequired, maxOccurrences, valuePlaceholder == null ? ArgsMessages.INFO_PLACEHOLDER_DN.get() : valuePlaceholder, description);
        this.defaultValues = defaultValues == null || defaultValues.isEmpty() ? null : Collections.unmodifiableList(defaultValues);
        this.values = new ArrayList(5);
        this.validators = new ArrayList<ArgumentValueValidator>(5);
    }

    private DNArgument(@NotNull DNArgument source2) {
        super(source2);
        this.defaultValues = source2.defaultValues;
        this.values = new ArrayList(5);
        this.validators = new ArrayList<ArgumentValueValidator>(source2.validators);
    }

    @Nullable
    public List<DN> getDefaultValues() {
        return this.defaultValues;
    }

    public void addValueValidator(@NotNull ArgumentValueValidator validator) {
        this.validators.add(validator);
    }

    @Override
    protected void addValue(@NotNull String valueString) throws ArgumentException {
        DN parsedDN;
        try {
            parsedDN = new DN(valueString);
        } catch (LDAPException le) {
            Debug.debugException(le);
            throw new ArgumentException(ArgsMessages.ERR_DN_VALUE_NOT_DN.get(valueString, this.getIdentifierString(), le.getMessage()), le);
        }
        if (this.values.size() >= this.getMaxOccurrences()) {
            throw new ArgumentException(ArgsMessages.ERR_ARG_MAX_OCCURRENCES_EXCEEDED.get(this.getIdentifierString()));
        }
        for (ArgumentValueValidator v : this.validators) {
            v.validateArgumentValue(this, valueString);
        }
        this.values.add(parsedDN);
    }

    @Nullable
    public DN getValue() {
        if (this.values.isEmpty()) {
            if (this.defaultValues == null || this.defaultValues.isEmpty()) {
                return null;
            }
            return this.defaultValues.get(0);
        }
        return this.values.get(0);
    }

    @NotNull
    public List<DN> getValues() {
        if (this.values.isEmpty() && this.defaultValues != null) {
            return this.defaultValues;
        }
        return Collections.unmodifiableList(this.values);
    }

    @Nullable
    public String getStringValue() {
        DN valueDN = this.getValue();
        if (valueDN == null) {
            return null;
        }
        return valueDN.toString();
    }

    @Override
    @NotNull
    public List<String> getValueStringRepresentations(boolean useDefault) {
        if (this.values.isEmpty()) {
            if (useDefault && this.defaultValues != null) {
                ArrayList<String> valueStrings = new ArrayList<String>(this.defaultValues.size());
                for (DN dn : this.defaultValues) {
                    valueStrings.add(dn.toString());
                }
                return Collections.unmodifiableList(valueStrings);
            }
            return Collections.emptyList();
        }
        ArrayList<String> valueStrings = new ArrayList<String>(this.values.size());
        for (DN dn : this.values) {
            valueStrings.add(dn.toString());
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
        return ArgsMessages.INFO_DN_TYPE_NAME.get();
    }

    @Override
    @NotNull
    public String getValueConstraints() {
        return ArgsMessages.INFO_DN_CONSTRAINTS.get();
    }

    @Override
    protected void reset() {
        super.reset();
        this.values.clear();
    }

    @Override
    @NotNull
    public DNArgument getCleanCopy() {
        return new DNArgument(this);
    }

    @Override
    protected void addToCommandLine(@NotNull List<String> argStrings) {
        for (DN dn : this.values) {
            argStrings.add(this.getIdentifierString());
            if (this.isSensitive()) {
                argStrings.add("***REDACTED***");
                continue;
            }
            argStrings.add(String.valueOf(dn));
        }
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("DNArgument(");
        this.appendBasicToStringInfo(buffer);
        if (this.defaultValues != null && !this.defaultValues.isEmpty()) {
            if (this.defaultValues.size() == 1) {
                buffer.append(", defaultValue='");
                buffer.append(this.defaultValues.get(0).toString());
            } else {
                buffer.append(", defaultValues={");
                Iterator<DN> iterator2 = this.defaultValues.iterator();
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

