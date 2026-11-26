/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.args;

import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.persist.PersistUtils;
import com.unboundid.ldap.sdk.schema.Schema;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.args.ArgsMessages;
import com.unboundid.util.args.Argument;
import com.unboundid.util.args.ArgumentException;
import com.unboundid.util.args.ArgumentValueValidator;
import java.io.Serializable;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class AttributeNameArgumentValueValidator
extends ArgumentValueValidator
implements Serializable {
    private static final long serialVersionUID = 1781129993679474323L;
    private final boolean allowOptions;
    @Nullable
    private final Schema schema;

    public AttributeNameArgumentValueValidator() {
        this(false, null);
    }

    public AttributeNameArgumentValueValidator(boolean allowOptions, @Nullable Schema schema) {
        this.allowOptions = allowOptions;
        this.schema = schema;
    }

    public boolean allowOptions() {
        return this.allowOptions;
    }

    @Nullable
    public Schema getSchema() {
        return this.schema;
    }

    @Override
    public void validateArgumentValue(@NotNull Argument argument, @NotNull String valueString) throws ArgumentException {
        String baseName;
        StringBuilder errorMessage = new StringBuilder();
        if (!PersistUtils.isValidLDAPName(valueString, this.allowOptions, errorMessage)) {
            throw new ArgumentException(ArgsMessages.ERR_ATTR_NAME_VALIDATOR_INVALID_VALUE.get(valueString, argument.getIdentifierString(), String.valueOf(errorMessage)));
        }
        if (this.schema != null && this.schema.getAttributeType(baseName = Attribute.getBaseName(valueString)) == null) {
            throw new ArgumentException(ArgsMessages.ERR_ATTR_NAME_VALIDATOR_TYPE_NOT_DEFINED.get(valueString, argument.getIdentifierString(), baseName));
        }
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("AttributeNameArgumentValueValidator(allowOptions=");
        buffer.append(this.allowOptions);
        buffer.append(", hasSchema=");
        buffer.append(this.schema != null);
        buffer.append(')');
    }
}

