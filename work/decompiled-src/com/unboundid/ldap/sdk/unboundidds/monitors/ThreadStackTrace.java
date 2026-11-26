/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.monitors;

import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ThreadStackTrace
implements Serializable {
    private static final long serialVersionUID = 5032934844534051999L;
    private final int threadID;
    @NotNull
    private final List<StackTraceElement> stackTraceElements;
    @NotNull
    private final String threadName;

    public ThreadStackTrace(int threadID, @NotNull String threadName, @NotNull List<StackTraceElement> stackTraceElements) {
        this.threadID = threadID;
        this.threadName = threadName;
        this.stackTraceElements = Collections.unmodifiableList(stackTraceElements);
    }

    public int getThreadID() {
        return this.threadID;
    }

    @NotNull
    public String getThreadName() {
        return this.threadName;
    }

    @NotNull
    public List<StackTraceElement> getStackTraceElements() {
        return this.stackTraceElements;
    }
}

