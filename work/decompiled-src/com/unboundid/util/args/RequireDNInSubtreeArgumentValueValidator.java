/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.args;

import com.unboundid.ldap.sdk.DN;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import com.unboundid.util.args.ArgsMessages;
import com.unboundid.util.args.Argument;
import com.unboundid.util.args.ArgumentException;
import com.unboundid.util.args.ArgumentValueValidator;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class RequireDNInSubtreeArgumentValueValidator
extends ArgumentValueValidator
implements Serializable {
    private static final long serialVersionUID = -4517307608327628921L;
    @NotNull
    private final List<DN> baseDNs;

    public RequireDNInSubtreeArgumentValueValidator(@NotNull DN ... baseDNs) {
        this(StaticUtils.toList(baseDNs));
    }

    public RequireDNInSubtreeArgumentValueValidator(@NotNull Collection<DN> baseDNs) {
        Validator.ensureNotNull(baseDNs);
        Validator.ensureFalse(baseDNs.isEmpty());
        this.baseDNs = Collections.unmodifiableList(new ArrayList<DN>(baseDNs));
    }

    @NotNull
    public List<DN> getBaseDNs() {
        return this.baseDNs;
    }

    @Override
    public void validateArgumentValue(@NotNull Argument argument, @NotNull String valueString) throws ArgumentException {
        DN dn;
        try {
            dn = new DN(valueString);
        } catch (Exception e) {
            Debug.debugException(e);
            throw new ArgumentException(ArgsMessages.ERR_REQUIRE_DN_IN_SUBTREE_VALIDATOR_VALUE_NOT_DN.get(valueString, argument.getIdentifierString()), e);
        }
        if (this.baseDNs.size() == 1) {
            if (!dn.isDescendantOf(this.baseDNs.get(0), true)) {
                throw new ArgumentException(ArgsMessages.ERR_REQUIRE_DN_IN_SUBTREE_VALIDATOR_VALUE_NOT_IN_SUBTREE.get(valueString, argument.getIdentifierString(), String.valueOf(this.baseDNs.get(0))));
            }
        } else {
            StringBuilder dnList = new StringBuilder();
            Iterator<DN> iterator2 = this.baseDNs.iterator();
            while (iterator2.hasNext()) {
                DN baseDN = iterator2.next();
                if (dn.isDescendantOf(baseDN, true)) {
                    return;
                }
                dnList.append('\'');
                dnList.append(baseDN);
                dnList.append('\'');
                if (!iterator2.hasNext()) continue;
                dnList.append(", ");
            }
            throw new ArgumentException(ArgsMessages.ERR_REQUIRE_DN_IN_SUBTREE_VALIDATOR_VALUE_NOT_IN_SUBTREES.get(valueString, argument.getIdentifierString(), dnList.toString()));
        }
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("RequireDNInSubtreeArgumentValueValidator(baseDNs={");
        Iterator<DN> iterator2 = this.baseDNs.iterator();
        while (iterator2.hasNext()) {
            buffer.append('\'');
            buffer.append(iterator2.next().toString());
            buffer.append('\'');
            if (!iterator2.hasNext()) continue;
            buffer.append(", ");
        }
        buffer.append("})");
    }
}

