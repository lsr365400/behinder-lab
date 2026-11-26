/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@InternalUseOnly
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
final class QuotingRequirements
implements Serializable {
    private static final long serialVersionUID = -1430038162579028168L;
    private final boolean requiresSingleQuotesOnUnix;
    private final boolean requiresDoubleQuotesOnUnix;
    private final boolean includesSingleQuote;
    private final boolean includesDoubleQuote;

    QuotingRequirements(boolean requiresSingleQuotesOnUnix, boolean requiresDoubleQuotesOnUnix, boolean includesSingleQuote, boolean includesDoubleQuote) {
        this.requiresSingleQuotesOnUnix = requiresSingleQuotesOnUnix;
        this.requiresDoubleQuotesOnUnix = requiresDoubleQuotesOnUnix;
        this.includesSingleQuote = includesSingleQuote;
        this.includesDoubleQuote = includesDoubleQuote;
    }

    public boolean requiresSingleQuotesOnUnix() {
        return this.requiresSingleQuotesOnUnix;
    }

    public boolean requiresDoubleQuotesOnUnix() {
        return this.requiresDoubleQuotesOnUnix;
    }

    public boolean includesSingleQuote() {
        return this.includesSingleQuote;
    }

    public boolean includesDoubleQuote() {
        return this.includesDoubleQuote;
    }
}

