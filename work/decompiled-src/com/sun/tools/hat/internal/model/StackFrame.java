/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.Snapshot;

public class StackFrame {
    public static final int LINE_NUMBER_UNKNOWN = -1;
    public static final int LINE_NUMBER_COMPILED = -2;
    public static final int LINE_NUMBER_NATIVE = -3;
    private String methodName;
    private String methodSignature;
    private String className;
    private String sourceFileName;
    private int lineNumber;

    public StackFrame(String string, String string2, String string3, String string4, int n) {
        this.methodName = string;
        this.methodSignature = string2;
        this.className = string3;
        this.sourceFileName = string4;
        this.lineNumber = n;
    }

    public void resolve(Snapshot snapshot) {
    }

    public String getMethodName() {
        return this.methodName;
    }

    public String getMethodSignature() {
        return this.methodSignature;
    }

    public String getClassName() {
        return this.className;
    }

    public String getSourceFileName() {
        return this.sourceFileName;
    }

    public String getLineNumber() {
        switch (this.lineNumber) {
            case -1: {
                return "(unknown)";
            }
            case -2: {
                return "(compiled method)";
            }
            case -3: {
                return "(native method)";
            }
        }
        return Integer.toString(this.lineNumber, 10);
    }
}

