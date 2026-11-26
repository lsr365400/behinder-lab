/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.util;

import com.sun.tools.javac.api.DiagnosticFormatter;
import java.util.Locale;
import java.util.Set;
import javax.tools.Diagnostic;

public class ForwardingDiagnosticFormatter<D extends Diagnostic<?>, F extends DiagnosticFormatter<D>>
implements DiagnosticFormatter<D> {
    protected F formatter;
    protected ForwardingConfiguration configuration;

    public ForwardingDiagnosticFormatter(F f) {
        this.formatter = f;
        this.configuration = new ForwardingConfiguration(f.getConfiguration());
    }

    public F getDelegatedFormatter() {
        return this.formatter;
    }

    @Override
    public DiagnosticFormatter.Configuration getConfiguration() {
        return this.configuration;
    }

    @Override
    public boolean displaySource(D d) {
        return this.formatter.displaySource(d);
    }

    @Override
    public String format(D d, Locale locale) {
        return this.formatter.format(d, locale);
    }

    @Override
    public String formatKind(D d, Locale locale) {
        return this.formatter.formatKind(d, locale);
    }

    @Override
    public String formatMessage(D d, Locale locale) {
        return this.formatter.formatMessage(d, locale);
    }

    @Override
    public String formatPosition(D d, DiagnosticFormatter.PositionKind positionKind, Locale locale) {
        return this.formatter.formatPosition(d, positionKind, locale);
    }

    @Override
    public String formatSource(D d, boolean bl, Locale locale) {
        return this.formatter.formatSource(d, bl, locale);
    }

    public static class ForwardingConfiguration
    implements DiagnosticFormatter.Configuration {
        protected DiagnosticFormatter.Configuration configuration;

        public ForwardingConfiguration(DiagnosticFormatter.Configuration configuration) {
            this.configuration = configuration;
        }

        public DiagnosticFormatter.Configuration getDelegatedConfiguration() {
            return this.configuration;
        }

        @Override
        public int getMultilineLimit(DiagnosticFormatter.Configuration.MultilineLimit multilineLimit) {
            return this.configuration.getMultilineLimit(multilineLimit);
        }

        @Override
        public Set<DiagnosticFormatter.Configuration.DiagnosticPart> getVisible() {
            return this.configuration.getVisible();
        }

        @Override
        public void setMultilineLimit(DiagnosticFormatter.Configuration.MultilineLimit multilineLimit, int n) {
            this.configuration.setMultilineLimit(multilineLimit, n);
        }

        @Override
        public void setVisible(Set<DiagnosticFormatter.Configuration.DiagnosticPart> set) {
            this.configuration.setVisible(set);
        }
    }
}

