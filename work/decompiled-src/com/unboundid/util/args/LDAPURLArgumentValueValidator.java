/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.args;

import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPURL;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.args.ArgsMessages;
import com.unboundid.util.args.Argument;
import com.unboundid.util.args.ArgumentException;
import com.unboundid.util.args.ArgumentValueValidator;
import java.io.Serializable;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class LDAPURLArgumentValueValidator
extends ArgumentValueValidator
implements Serializable {
    private static final long serialVersionUID = -8867023666922488786L;
    private final boolean requireAttributes;
    private final boolean requireBaseDN;
    private final boolean requireFilter;
    private final boolean requireHost;
    private final boolean requirePort;
    private final boolean requireScope;

    public LDAPURLArgumentValueValidator() {
        this(false, false, false, false, false, false);
    }

    public LDAPURLArgumentValueValidator(boolean requireHost, boolean requirePort, boolean requireBaseDN, boolean requireAttributes, boolean requireScope, boolean requireFilter) {
        this.requireHost = requireHost;
        this.requirePort = requirePort;
        this.requireBaseDN = requireBaseDN;
        this.requireAttributes = requireAttributes;
        this.requireScope = requireScope;
        this.requireFilter = requireFilter;
    }

    public boolean requireHost() {
        return this.requireHost;
    }

    public boolean requirePort() {
        return this.requirePort;
    }

    public boolean requireBaseDN() {
        return this.requireBaseDN;
    }

    public boolean requireAttributes() {
        return this.requireAttributes;
    }

    public boolean requireScope() {
        return this.requireScope;
    }

    public boolean requireFilter() {
        return this.requireFilter;
    }

    @Override
    public void validateArgumentValue(@NotNull Argument argument, @NotNull String valueString) throws ArgumentException {
        LDAPURL ldapURL;
        try {
            ldapURL = new LDAPURL(valueString);
        } catch (LDAPException e) {
            Debug.debugException(e);
            throw new ArgumentException(ArgsMessages.ERR_LDAP_URL_VALIDATOR_VALUE_NOT_LDAP_URL.get(valueString, argument.getIdentifierString(), e.getMessage()), e);
        }
        if (this.requireHost && !ldapURL.hostProvided()) {
            throw new ArgumentException(ArgsMessages.ERR_LDAP_URL_VALIDATOR_MISSING_HOST.get(valueString, argument.getIdentifierString()));
        }
        if (this.requirePort && !ldapURL.portProvided()) {
            throw new ArgumentException(ArgsMessages.ERR_LDAP_URL_VALIDATOR_MISSING_PORT.get(valueString, argument.getIdentifierString()));
        }
        if (this.requireBaseDN && !ldapURL.baseDNProvided()) {
            throw new ArgumentException(ArgsMessages.ERR_LDAP_URL_VALIDATOR_MISSING_BASE_DN.get(valueString, argument.getIdentifierString()));
        }
        if (this.requireAttributes && !ldapURL.attributesProvided()) {
            throw new ArgumentException(ArgsMessages.ERR_LDAP_URL_VALIDATOR_MISSING_ATTRIBUTES.get(valueString, argument.getIdentifierString()));
        }
        if (this.requireScope && !ldapURL.scopeProvided()) {
            throw new ArgumentException(ArgsMessages.ERR_LDAP_URL_VALIDATOR_MISSING_SCOPE.get(valueString, argument.getIdentifierString()));
        }
        if (this.requireFilter && !ldapURL.filterProvided()) {
            throw new ArgumentException(ArgsMessages.ERR_LDAP_URL_VALIDATOR_MISSING_FILTER.get(valueString, argument.getIdentifierString()));
        }
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("LDAPURLArgumentValueValidator(requireHost=");
        buffer.append(this.requireHost);
        buffer.append(", requirePort=");
        buffer.append(this.requirePort);
        buffer.append(", requireBaseDN=");
        buffer.append(this.requireBaseDN);
        buffer.append(", requireAttributes=");
        buffer.append(this.requireAttributes);
        buffer.append(", requireScope=");
        buffer.append(this.requireScope);
        buffer.append(", requireFilter=");
        buffer.append(this.requireFilter);
        buffer.append(')');
    }
}

