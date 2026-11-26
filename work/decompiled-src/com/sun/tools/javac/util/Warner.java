/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.util;

import com.sun.tools.javac.code.Lint;
import com.sun.tools.javac.util.JCDiagnostic;
import java.util.EnumSet;

public class Warner {
    private JCDiagnostic.DiagnosticPosition pos = null;
    protected boolean warned = false;
    private EnumSet<Lint.LintCategory> nonSilentLintSet = EnumSet.noneOf(Lint.LintCategory.class);
    private EnumSet<Lint.LintCategory> silentLintSet = EnumSet.noneOf(Lint.LintCategory.class);

    public JCDiagnostic.DiagnosticPosition pos() {
        return this.pos;
    }

    public void warn(Lint.LintCategory lintCategory) {
        this.nonSilentLintSet.add(lintCategory);
    }

    public void silentWarn(Lint.LintCategory lintCategory) {
        this.silentLintSet.add(lintCategory);
    }

    public Warner(JCDiagnostic.DiagnosticPosition diagnosticPosition) {
        this.pos = diagnosticPosition;
    }

    public boolean hasSilentLint(Lint.LintCategory lintCategory) {
        return this.silentLintSet.contains((Object)lintCategory);
    }

    public boolean hasNonSilentLint(Lint.LintCategory lintCategory) {
        return this.nonSilentLintSet.contains((Object)lintCategory);
    }

    public boolean hasLint(Lint.LintCategory lintCategory) {
        return this.hasSilentLint(lintCategory) || this.hasNonSilentLint(lintCategory);
    }

    public void clear() {
        this.nonSilentLintSet.clear();
        this.silentLintSet.clear();
        this.warned = false;
    }

    public Warner() {
        this(null);
    }
}

