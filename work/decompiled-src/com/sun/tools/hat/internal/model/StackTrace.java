/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.Snapshot;
import com.sun.tools.hat.internal.model.StackFrame;

public class StackTrace {
    private StackFrame[] frames;

    public StackTrace(StackFrame[] stackFrameArray) {
        this.frames = stackFrameArray;
    }

    public StackTrace traceForDepth(int n) {
        if (n >= this.frames.length) {
            return this;
        }
        StackFrame[] stackFrameArray = new StackFrame[n];
        System.arraycopy(this.frames, 0, stackFrameArray, 0, n);
        return new StackTrace(stackFrameArray);
    }

    public void resolve(Snapshot snapshot) {
        for (int i = 0; i < this.frames.length; ++i) {
            this.frames[i].resolve(snapshot);
        }
    }

    public StackFrame[] getFrames() {
        return this.frames;
    }
}

