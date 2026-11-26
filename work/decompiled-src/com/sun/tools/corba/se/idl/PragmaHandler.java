/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Preprocessor;
import com.sun.tools.corba.se.idl.SymtabEntry;
import java.io.IOException;

public abstract class PragmaHandler {
    private Preprocessor preprocessor = null;

    public abstract boolean process(String var1, String var2) throws IOException;

    void init(Preprocessor preprocessor) {
        this.preprocessor = preprocessor;
    }

    protected String currentToken() {
        return this.preprocessor.currentToken();
    }

    protected SymtabEntry getEntryForName(String string) {
        return this.preprocessor.getEntryForName(string);
    }

    protected String getStringToEOL() throws IOException {
        return this.preprocessor.getStringToEOL();
    }

    protected String getUntil(char c) throws IOException {
        return this.preprocessor.getUntil(c);
    }

    protected String nextToken() throws IOException {
        return this.preprocessor.nextToken();
    }

    protected SymtabEntry scopedName() throws IOException {
        return this.preprocessor.scopedName();
    }

    protected void skipToEOL() throws IOException {
        this.preprocessor.skipToEOL();
    }

    protected String skipUntil(char c) throws IOException {
        return this.preprocessor.skipUntil(c);
    }

    protected void parseException(String string) {
        this.preprocessor.parseException(string);
    }

    protected void openScope(SymtabEntry symtabEntry) {
    }

    protected void closeScope(SymtabEntry symtabEntry) {
    }
}

