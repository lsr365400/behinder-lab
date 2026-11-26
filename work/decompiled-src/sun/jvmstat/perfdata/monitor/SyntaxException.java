/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.jvmstat.perfdata.monitor;

public class SyntaxException
extends Exception {
    int lineno;

    public SyntaxException(int n) {
        this.lineno = n;
    }

    @Override
    public String getMessage() {
        return "syntax error at line " + this.lineno;
    }
}

