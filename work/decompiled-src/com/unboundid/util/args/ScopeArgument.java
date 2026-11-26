/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.args;

import com.unboundid.ldap.sdk.SearchScope;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.args.ArgsMessages;
import com.unboundid.util.args.Argument;
import com.unboundid.util.args.ArgumentException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class ScopeArgument
extends Argument {
    @NotNull
    private static final Map<String, SearchScope> SCOPE_STRINGS;
    private static final long serialVersionUID = 5962857448814911423L;
    @NotNull
    private final AtomicReference<SearchScope> value;
    @Nullable
    private final SearchScope defaultValue;

    public ScopeArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, @NotNull String description) throws ArgumentException {
        this(shortIdentifier, longIdentifier, false, null, description);
    }

    public ScopeArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, boolean isRequired, @Nullable String valuePlaceholder, @NotNull String description) throws ArgumentException {
        this(shortIdentifier, longIdentifier, isRequired, valuePlaceholder, description, null);
    }

    public ScopeArgument(@Nullable Character shortIdentifier, @Nullable String longIdentifier, boolean isRequired, @Nullable String valuePlaceholder, @NotNull String description, @Nullable SearchScope defaultValue) throws ArgumentException {
        super(shortIdentifier, longIdentifier, isRequired, 1, valuePlaceholder == null ? ArgsMessages.INFO_PLACEHOLDER_SCOPE.get() : valuePlaceholder, description);
        this.defaultValue = defaultValue;
        this.value = new AtomicReference();
    }

    private ScopeArgument(@NotNull ScopeArgument source2) {
        super(source2);
        this.defaultValue = source2.defaultValue;
        this.value = new AtomicReference();
    }

    @Nullable
    public SearchScope getDefaultValue() {
        return this.defaultValue;
    }

    @Override
    protected void addValue(@NotNull String valueString) throws ArgumentException {
        SearchScope scope = SCOPE_STRINGS.get(StaticUtils.toLowerCase(valueString));
        if (scope == null) {
            throw new ArgumentException(ArgsMessages.ERR_SCOPE_VALUE_NOT_VALID.get(valueString, this.getIdentifierString()));
        }
        if (!this.value.compareAndSet(null, scope)) {
            throw new ArgumentException(ArgsMessages.ERR_ARG_MAX_OCCURRENCES_EXCEEDED.get(this.getIdentifierString()));
        }
    }

    @Nullable
    public SearchScope getValue() {
        SearchScope s = this.value.get();
        if (s == null) {
            return this.defaultValue;
        }
        return s;
    }

    @Override
    @NotNull
    public List<String> getValueStringRepresentations(boolean useDefault) {
        String scopeStr;
        SearchScope s = this.value.get();
        if (useDefault && s == null) {
            s = this.defaultValue;
        }
        if (s == null) {
            return Collections.emptyList();
        }
        switch (s.intValue()) {
            case 0: {
                scopeStr = "base";
                break;
            }
            case 1: {
                scopeStr = "one";
                break;
            }
            case 2: {
                scopeStr = "sub";
                break;
            }
            case 3: {
                scopeStr = "subordinates";
                break;
            }
            default: {
                scopeStr = s.getName();
            }
        }
        return Collections.singletonList(scopeStr);
    }

    @Override
    protected boolean hasDefaultValue() {
        return this.defaultValue != null;
    }

    @Override
    @NotNull
    public String getDataTypeName() {
        return ArgsMessages.INFO_SCOPE_TYPE_NAME.get();
    }

    @Override
    @NotNull
    public String getValueConstraints() {
        return ArgsMessages.INFO_SCOPE_CONSTRAINTS.get();
    }

    @Override
    protected void reset() {
        super.reset();
        this.value.set(null);
    }

    @Override
    @NotNull
    public ScopeArgument getCleanCopy() {
        return new ScopeArgument(this);
    }

    @Override
    protected void addToCommandLine(@NotNull List<String> argStrings) {
        SearchScope s = this.value.get();
        if (s != null) {
            if (this.isSensitive()) {
                argStrings.add(this.getIdentifierString());
                argStrings.add("***REDACTED***");
                return;
            }
            switch (s.intValue()) {
                case 0: {
                    argStrings.add(this.getIdentifierString());
                    argStrings.add("base");
                    break;
                }
                case 1: {
                    argStrings.add(this.getIdentifierString());
                    argStrings.add("one");
                    break;
                }
                case 2: {
                    argStrings.add(this.getIdentifierString());
                    argStrings.add("sub");
                    break;
                }
                case 3: {
                    argStrings.add(this.getIdentifierString());
                    argStrings.add("subordinates");
                }
            }
        }
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("ScopeArgument(");
        this.appendBasicToStringInfo(buffer);
        if (this.defaultValue != null) {
            buffer.append(", defaultValue='");
            switch (this.defaultValue.intValue()) {
                case 0: {
                    buffer.append("base");
                    break;
                }
                case 1: {
                    buffer.append("one");
                    break;
                }
                case 2: {
                    buffer.append("sub");
                    break;
                }
                case 3: {
                    buffer.append("subordinate");
                    break;
                }
                default: {
                    buffer.append(this.defaultValue.intValue());
                }
            }
            buffer.append('\'');
        }
        buffer.append(')');
    }

    static {
        HashMap<String, SearchScope> scopeMap = new HashMap<String, SearchScope>(StaticUtils.computeMapCapacity(21));
        scopeMap.put("base", SearchScope.BASE);
        scopeMap.put("baseobject", SearchScope.BASE);
        scopeMap.put("base-object", SearchScope.BASE);
        scopeMap.put("0", SearchScope.BASE);
        scopeMap.put("one", SearchScope.ONE);
        scopeMap.put("singlelevel", SearchScope.ONE);
        scopeMap.put("single-level", SearchScope.ONE);
        scopeMap.put("onelevel", SearchScope.ONE);
        scopeMap.put("one-level", SearchScope.ONE);
        scopeMap.put("1", SearchScope.ONE);
        scopeMap.put("sub", SearchScope.SUB);
        scopeMap.put("subtree", SearchScope.SUB);
        scopeMap.put("wholesubtree", SearchScope.SUB);
        scopeMap.put("whole-subtree", SearchScope.SUB);
        scopeMap.put("2", SearchScope.SUB);
        scopeMap.put("subord", SearchScope.SUBORDINATE_SUBTREE);
        scopeMap.put("subordinate", SearchScope.SUBORDINATE_SUBTREE);
        scopeMap.put("subordinates", SearchScope.SUBORDINATE_SUBTREE);
        scopeMap.put("subordinatesubtree", SearchScope.SUBORDINATE_SUBTREE);
        scopeMap.put("subordinate-subtree", SearchScope.SUBORDINATE_SUBTREE);
        scopeMap.put("3", SearchScope.SUBORDINATE_SUBTREE);
        SCOPE_STRINGS = Collections.unmodifiableMap(scopeMap);
    }
}

