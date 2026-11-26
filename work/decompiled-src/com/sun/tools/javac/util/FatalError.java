/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.util;

import com.sun.tools.javac.util.JCDiagnostic;

public class FatalError
extends Error {
    private static final long serialVersionUID = 0L;

    public FatalError(JCDiagnostic jCDiagnostic) {
        super(jCDiagnostic.toString());
    }

    public FatalError(JCDiagnostic jCDiagnostic, Throwable throwable) {
        super(jCDiagnostic.toString(), throwable);
    }

    public FatalError(String string) {
        super(string);
    }
}

